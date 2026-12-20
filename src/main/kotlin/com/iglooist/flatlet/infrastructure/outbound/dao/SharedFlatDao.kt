package com.iglooist.flatlet.infrastructure.outbound.dao

import com.iglooist.flatlet.domain.models.SharedFlat
import com.iglooist.flatlet.domain.repositories.SharedFlatRepository
import com.iglooist.flatlet.infrastructure.outbound.entities.SharedFlatEntity
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

/**
 * [SharedFlatRepository] adapter executing queries against the `shared_flat`
 * collection — same pattern as `FlatletDao`: `ReactiveMongoTemplate.find` with
 * `SharedFlatEntity`, then map each document to the domain `SharedFlat`.
 * The returned [Flux] is cold — the query runs on subscription.
 */
@Repository("sharedFlat")
class SharedFlatDao(
    @Autowired private val reactiveMongoTemplate: ReactiveMongoTemplate
): SharedFlatRepository {
    /** Runs [query] over `shared_flat` documents and maps each hit to a domain `SharedFlat`. */
    override fun get(query: Query): Flux<SharedFlat> =
        reactiveMongoTemplate.find(query, SharedFlatEntity::class.java)
            .map { it.toSharedFlat() }
}
