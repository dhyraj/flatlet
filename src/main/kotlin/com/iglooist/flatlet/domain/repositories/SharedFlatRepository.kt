package com.iglooist.flatlet.domain.repositories

import com.iglooist.flatlet.domain.models.SharedFlat
import org.springframework.data.mongodb.core.query.Query
import reactor.core.publisher.Flux

/**
 * Outbound port for reading shared-flat listings — see `FlatletRepository` for the
 * port/adapter rationale. Implemented by `SharedFlatDao` against the `shared_flat`
 * collection. Read-only: no save/delete operation exists yet.
 */
interface SharedFlatRepository {
    /** Runs [query] and streams the matching shared flats (cold [Flux], executes on subscribe). */
    fun get(query: Query): Flux<SharedFlat>
}
