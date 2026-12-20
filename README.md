# Flatlet

A **read-only, reactive search API** for rental accommodation listings — whole flats,
rooms in shared flats, and tenant ("seeker") requirements — backed by MongoDB.

It serves three listing types, searchable by city (and optionally locality), with
paging and sorting:

| Listing type | Endpoint                              | What it represents                                  |
|--------------|---------------------------------------|-----------------------------------------------------|
| Flatlet      | `GET /rh/v1/flatlet/{city}`           | A whole independent flat/unit offered for rent      |
| Sharing      | `GET /rh/v1/sharing/{city}`           | A room/bed offered inside an occupied shared flat   |
| Seeker       | `GET /rh/v1/seeker/{city}`            | What a prospective tenant is looking for            |

**Status:** MVP. The API is intentionally **read-only** — there are no
create/update/delete endpoints yet (see [Known limitations](#known-limitations--tech-debt)).

## Tech stack

| Component            | Choice                                                                 |
|----------------------|------------------------------------------------------------------------|
| Language / runtime   | Kotlin 1.9.25 on Java 21 (Gradle toolchain)                            |
| Framework            | Spring Boot 3.5.0-M3 (⚠️ milestone build) + Spring WebFlux             |
| Database             | MongoDB Atlas (reactive driver via `ReactiveMongoTemplate`)            |
| Async model          | Project Reactor (`Flux`) end-to-end; JSON arrays are streamed          |
| Logging              | kotlin-logging (SLF4J)                                                 |
| Build                | Gradle Kotlin DSL (`build.gradle.kts`), wrapper included               |
| Tests                | JUnit 5 (`contextLoads` smoke test only — see below)                   |

## Architecture

Hexagonal-style layering: the `domain` package defines models and repository
*ports*; `infrastructure` contains the adapters (REST in, MongoDB out).

```
Client ──HTTP──▶ Controllers           infrastructure/inbound   (DTO mapping)
                      │
                      ▼
                 Helpers (query builders)   domain/helpers        builds MongoDB Query
                      │
                      ▼
                 Repository ports       domain/repositories     (interfaces)
                      │
                      ▼
                 DAOs (adapters)        infrastructure/outbound  (ReactiveMongoTemplate)
                      │
                      ▼
                 Entities  ──▶  MongoDB collections: flat_let, shared_flat, tenant_preference
```

Request flow for e.g. `GET /rh/v1/sharing/Bangalore?locality=HSR`:

1. `SharedFlatController` binds parameters and applies defaults.
2. `SharedFlatHelper` builds a `Query` — `address.famousLocality == locality` and
   `address.city IN <city spelling variants>` (see *City matching*), plus paging/sort.
3. `SharedFlatDao` executes it against the `shared_flat` collection and maps each
   document entity → domain model.
4. The controller maps domain models → DTOs and streams them back as a JSON array.

### Project layout

```
src/main/kotlin/com/iglooist/flatlet/
├── FlatletApplication.kt            # entry point
├── domain/
│   ├── models/                      # Flatlet, SharedFlat, TenantPreference, Money, Address, …
│   ├── repositories/                # outbound ports (one interface per listing type)
│   ├── helpers/                     # @Service query builders (one per listing type)
│   ├── services/                    # FlatletService — currently an unused placeholder
│   └── common/                      # CityUtils, DbUtils (paging/sort), DbFieldConstant
├── infrastructure/
│   ├── configurations/              # WebConfig (CORS)
│   ├── inbound/
│   │   ├── controllers/             # the three GET endpoints
│   │   └── dto/                     # wire representations
│   └── outbound/
│       ├── configuration/           # MongoConfig (reactive client construction)
│       ├── dao/                     # repository adapters
│       ├── entities/                # @Document MongoDB mappings
│       └── common/                  # DbConstant (collection names)
└── resources/application.yaml       # (env-var driven) configuration
```

> `bin/` at the repo root is IDE build output (a copy of `src/`), gitignored — never edit it; edit `src/` only.

## Running locally

### Prerequisites

- **JDK 21** (the Gradle toolchain requests it automatically if installed)
- A reachable **MongoDB Atlas** cluster (SRV URI) — the app assumes an Atlas-style
  `mongodb+srv://` cluster; the three collections below are read as-is, there is no
  migration/seed code in this repo.

### Configuration

All MongoDB settings come from environment variables (no defaults in
`application.yaml` — startup fails if they are unset):

| Variable          | Used for                                                                 |
|-------------------|--------------------------------------------------------------------------|
| `MONGO_URI`       | Atlas SRV URI, **host-only form** (`mongodb+srv://<host>/…`, no embedded `user:pass@`). ⚠️ Only the host segment after `://` is used — see `MongoConfig` and limitation 7 |
| `MONGO_DATABASE`  | Database name (also embedded in the rebuilt connection string)         |
| `MONGO_USERNAME`  | Database user                                                            |
| `MONGO_PASSWORD`  | Database password (interpolated into the URI — must be URL-safe/pre-encoded if it contains `@ : /` etc.) |

> ⚠️ `MongoConfig` extracts only the host from `MONGO_URI` and rebuilds the
> connection string itself (`mongodb+srv://user:pass@host/db?retryWrites=true&w=majority&appName=practitioner`).
> Any other URI options you set are ignored, and credentials must **not** be embedded
> in `MONGO_URI` itself: if it contains `user:pass@host`, the extraction keeps that
> userinfo as part of the "host", the rebuilt string duplicates the credentials, and
> startup fails with *"The connection string contains invalid user information"*
> (verified against the committed code — see limitation 7). Use the host-only form
> shown in the `.env` template above.

A shell-style `.env` file is supported by convention (it is gitignored; Spring Boot
does **not** read it itself):

```bash
# .env — template only, fill in your own cluster values, never commit secrets
export MONGO_URI="mongodb+srv://<cluster-host>/<db>?retryWrites=true&w=majority"
export MONGO_DATABASE="<db-name>"
export MONGO_USERNAME="<db-user>"
export MONGO_PASSWORD="<db-password>"
```

### Start the app

```bash
set -a; source .env; set +a      # load MONGO_* into this shell
./gradlew bootRun                # serves on http://localhost:8080
```

Health check (the only actuator endpoint exposed):

```bash
curl http://localhost:8080/actuator/health
```

## API reference

All three endpoints are `GET`s returning a **streamed JSON array** of listing DTOs —
there is no pagination envelope; request the next page until you get a short/empty array.

```
GET /rh/v1/flatlet/{city}
GET /rh/v1/sharing/{city}
GET /rh/v1/seeker/{city}
```

### Parameters

| Name       | In    | Required | Default                  | Meaning                                                                 |
|------------|-------|----------|--------------------------|-------------------------------------------------------------------------|
| `city`     | path  | yes      | —                        | City to search, any casing (`bangalore`, `Bangalore`, …). See *City matching* |
| `locality` | query | flatlet/sharing: no<br>seeker: **yes** (HTTP 400 if missing) | — | Restricts results to one locality within the city                   |
| `page`     | query | no       | `0`                      | 0-based page index                                                      |
| `size`     | query | no       | `24` (`api.get.page-size` in `application.yaml`) | Items per page                              |
| `sort`     | query | no       | unsorted                 | MongoDB field path; prefix with `-` for descending, e.g. `sort=-createdAt`, `sort=rent.amount` |

**City matching:** city comparison is case-sensitive on the stored data, so the API
expands the requested city into stored spellings to try: Bangalore/Bengaluru get
Title/lower/UPPER-case variants of *both* names; Chennai, Hyderabad, Mumbai, Delhi
and Kolkata get their single Title-case form; any other city is matched against its
capitalised form only. Rows stored with unexpected casing (outside Bangalore) will
not be found. **Locality** matching is exact and case-sensitive.

**Locality field:** locality searches filter on the stored path
`address.famousLocality`, exact match — documents must hold the locality there.

### Examples

```bash
# Whole flats in Bangalore, newest first
curl 'http://localhost:8080/rh/v1/flatlet/Bangalore?sort=-createdAt&page=0&size=5'

# Shared rooms in HSR Layout, Bangalore
curl 'http://localhost:8080/rh/v1/sharing/bangalore?locality=HSR Layout'

# Tenant seekers in Mumbai locality (locality is mandatory here)
curl 'http://localhost:8080/rh/v1/seeker/Mumbai?locality=Andheri West'
```

Illustrative response item (whole flat):

```json
{
  "id": "665f1a2b…",
  "availability": "2026-08-01",
  "address": { "street": "…", "locality": "Koramangala", "city": "Bangalore", "state": "Karnataka", "pin": 560095 },
  "area": { "value": 1200, "unit": "sqft" },
  "bhk": "2BHK",
  "furnish": "SEMI_FURNISHED",
  "rent": { "amount": 35000, "currency": "INR" },
  "maintenance": { "amount": 2000, "currency": "INR" },
  "brokerage": { "amount": 35000, "currency": "INR" },
  "deposit": { "amount": 70000, "currency": "INR" },
  "contacts": ["…"],
  "images": ["…"],
  "createdAt": "2026-07-01T10:15:30", "updatedAt": "2026-07-01T10:15:30"
}
```

CORS is wide open (any origin pattern, credentials allowed, all paths) for frontend
development — see `WebConfig`; tighten it before exposing the API beyond trusted clients.

## Data model

Documents are read from three MongoDB collections (`DbConstant`):

| Collection           | Domain model       | DTO                | Notes                                  |
|----------------------|--------------------|--------------------|----------------------------------------|
| `flat_let`           | `Flatlet`          | `FlatletDto`       | Whole flats; costs = rent/maintenance/brokerage/deposit |
| `shared_flat`        | `SharedFlat`       | `SharedFlatDto`    | Rooms in shared flats; adds room counts, bathroom type, setup/other recurring costs, sharing preferences; DTO omits actor/post/group ids |
| `tenant_preference`  | `TenantPreference` | `TenantPreferenceDto` | Seeker demand: preferred `addresses` (list), budget range, ownership (`SHARED`/`PRIVATE`), bedrooms |

Shared embedded shapes: `Address` (street, landmark, subLocality, locality, city,
state, pin), `Area` (`value` + `unit`, default `"sqft"`), `Money` (`amount` int +
`currency`, default `"INR"`), `Furnish`, `Gender`, `SharingPreference`, `Budget`.
Most listing fields are nullable by design — upstream documents routinely omit parts
of an address or individual costs. `actorId`/`postId`/`groupId` on each record are
provenance ids of the upstream actor/post/group the listing came from.

## Build & test

```bash
./gradlew test     # smoke test only
./gradlew build    # compile + test + assemble boot jar in build/libs/
```

The single test (`FlatletApplicationTests.contextLoads`) boots the full Spring
context; it requires the `MONGO_*` variables to be set (placeholders are resolved at
startup), but no live database connection. With a host-only `MONGO_URI` it passes;
with a credential-embedded Atlas URI it currently fails in `MongoConfig` (limitation
7 — verified pre-existing on `HEAD`, not a test/environment fluke). There is no
other automated coverage yet — controllers, query helpers and DAOs are untested.

## Security

Secrets are never committed: `.env` and `.idea/` are gitignored, and all MongoDB
settings come from environment variables. Two layers keep it that way:

1. **GitHub** — enable **Secret scanning** and **Push protection** in the repo's
   *Settings → Code security* (public repos: free). Push protection blocks a push
   server-side even if a local hook is bypassed; a leaked credential must still be
   rotated immediately.
2. **Local pre-commit hook** — blocks committing likely secrets before they leave
   your machine, using [gitleaks](https://github.com/gitleaks/gitleaks):

   ```bash
   brew install gitleaks                      # macOS; see gitleaks releases for other OSes
   git config core.hooksPath .githooks        # once per clone, uses the tracked hook
   ```

   The hook (`.githooks/pre-commit`, config in `.gitleaks.toml`) scans staged
   changes with redacted output. A full-history check is
   `gitleaks git . --redact` (currently: no leaks found). If it ever flags
   something real: **rotate the credential first**, then remove it from history —
   deleting the line alone is not enough, since it remains in git history.

## Known limitations / tech debt

Found during review; documented here rather than silently fixed, since behaviour
changes were out of scope for the documentation pass:

1. **Read-only MVP** — no write endpoints, and `FlatletService` (domain service) is an
   empty, unused placeholder. The unused inverse mappers (`Dto.toDomain()`,
   `Entity.from(domain)`) exist for a future write path; note `Entity.from(...)`
   currently does **not** copy the domain `id`.
2. **Seeker endpoint quirks** — `locality` is bound as `required` (so the city-wide
   fallback is unreachable via HTTP), and the seeker helpers query singular
   `address.*` paths while `TenantPreferenceEntity` maps a plural `addresses` list.
   Verify against the real documents before relying on seeker search.
3. **Matching strictness** — city variants exist only for Bangalore/Bengaluru (other
   cities: single Title-case form); locality is exact, case-sensitive, and must be
   stored in `address.famousLocality`.
4. **Misleading logs** — in the flatlet/sharing controllers,
   `"Fetched ${flux.count()} …"` interpolates the `Mono<Long>` object returned by
   `Flux.count()`, not the number of results (the flatlet controller's line also says
   "shared flats", a copy-paste artefact).
5. **Force-unwraps** — DTO/entity mapping uses `id!!` (and
   `TenantPreferenceHelper.getByCity` uses `page!!`/`size!!`), so null-id objects throw
   `NullPointerException` instead of a domain error.
6. **No input validation / error model** — negative `page`/`size` surface as Spring
   500s; there is no auth on any endpoint, and `/actuator/health` exposes details
   (`show-details: always`).
7. **Connection-string assembly** — `MongoConfig` discards most of `MONGO_URI`
   (scheme/query/options), hardcodes `appName=practitioner`, and inserts credentials
   unencoded. Worse, `extractMongoHost` stops at the first `/`, so a `MONGO_URI` with
   embedded `user:pass@` keeps the userinfo in the "host" — the rebuilt string then
   contains the credentials twice and the driver rejects it (*"invalid user
   information"*). This makes the shipped `.env` shape (full Atlas URI) fail at
   startup, including `contextLoads`; the workaround until extraction strips
   userinfo is a host-only `MONGO_URI` (verified: test passes with that override, no
   live DB needed).
8. **Duplication** — the three helpers/controllers/DTO/entity/DAO sets are near-identical
   (a generic implementation would remove ~⅔ of the code); `kotlin-reflect` and
   `jackson-module-kotlin` are declared twice in `build.gradle.kts`; `CityUtils` uses
   the deprecated `capitalize()`; `Money.fromMap` is unused and throws on decimal amounts.
9. **Milestone dependency** — Spring Boot `3.5.0-M3` (plus the milestone Maven repo) —
   bump to a stable release when convenient.

Suggested next steps, in order: (1) add tests around the helpers/controllers with a
fake repository/in-memory Mongo; (2) genericise the three vertical slices; (3) decide
the seeker `address` vs `addresses` document shape and fix the query paths; (4) add
validation + a uniform error response; (5) write endpoints behind auth when the
product needs them.

## Reference

The Spring Initializr-generated `HELP.md` (framework documentation links) is still in
the repo root. This README is the project guide; `HELP.md` remains framework reference only.
