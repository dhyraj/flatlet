package com.iglooist.flatlet.domain.repositories

import com.iglooist.flatlet.domain.models.Flatlet
import org.springframework.data.mongodb.core.query.Query
import reactor.core.publisher.Flux

/**
 * Outbound port for reading whole-flat listings.
 *
 * The domain defines *what* is asked (an already-built MongoDB [Query], including its
 * criteria, paging and sort) and the infrastructure layer supplies *how* it is executed:
 * `FlatletDao` runs the query against the `flat_let` collection with
 * `ReactiveMongoTemplate` and maps documents back to [Flatlet]. Read-only by design —
 * there is intentionally no save/delete operation yet.
 */
interface FlatletRepository {
    /** Runs [query] and streams the matching flats (cold [Flux], executes on subscribe). */
    fun get(query: Query): Flux<Flatlet>
}
