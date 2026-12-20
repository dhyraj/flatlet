package com.iglooist.flatlet.domain.repositories

import com.iglooist.flatlet.domain.models.TenantPreference
import org.springframework.data.mongodb.core.query.Query
import reactor.core.publisher.Flux

/**
 * Outbound port for reading tenant ("seeker") preference records — see
 * `FlatletRepository` for the port/adapter rationale. Implemented by
 * `TenantPreferenceDao` against the `tenant_preference` collection. Read-only:
 * no save/delete operation exists yet.
 */
interface TenantPreferenceRepository {
    /** Runs [query] and streams the matching preferences (cold [Flux], executes on subscribe). */
    fun get(query: Query): Flux<TenantPreference>
}
