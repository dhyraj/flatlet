package com.iglooist.flatlet.infrastructure.outbound.dao

import com.iglooist.flatlet.domain.models.Flatlet
import com.iglooist.flatlet.domain.repositories.FlatletRepository
import com.iglooist.flatlet.infrastructure.outbound.entities.FlatletEntity
import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

/**
 * [FlatletRepository] adapter executing queries against the `flat_let` collection.
 *
 * Uses the shared `ReactiveMongoTemplate` bean (see `MongoConfig`): `find` with
 * `FlatletEntity` applies the query's criteria/paging/sort, and each document is then
 * mapped to the domain [Flatlet] via `FlatletEntity.toFlatlet()`. The returned [Flux]
 * is cold — the query runs on subscription.
 */
@Repository("flatlet")
class FlatletDao(
    @Autowired private val reactiveMongoTemplate: ReactiveMongoTemplate
) : FlatletRepository {

    private final val logger = KotlinLogging.logger { }

    /** Runs [query] over `flat_let` documents and maps each hit to a domain [Flatlet]. */
    override fun get(query: Query): Flux<Flatlet> {
        return reactiveMongoTemplate.find(query, FlatletEntity::class.java)
            .map { it.toFlatlet() }
    }
}
