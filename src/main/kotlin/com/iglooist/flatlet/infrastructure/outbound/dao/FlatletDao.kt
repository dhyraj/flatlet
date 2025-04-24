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

@Repository("flatlet")
class FlatletDao(
    @Autowired private val reactiveMongoTemplate: ReactiveMongoTemplate
) : FlatletRepository {

    private final val logger = KotlinLogging.logger { }

    override fun get(query: Query): Flux<Flatlet> {
        return reactiveMongoTemplate.find(query, FlatletEntity::class.java)
            .map { it.toFlatlet() }
    }
}