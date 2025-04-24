package com.iglooist.flatlet.infrastructure.outbound.dao

import com.iglooist.flatlet.domain.models.SharedFlat
import com.iglooist.flatlet.domain.repositories.SharedFlatRepository
import com.iglooist.flatlet.infrastructure.outbound.entities.SharedFlatEntity
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

@Repository("sharedFlat")
class SharedFlatDao(
    @Autowired private val reactiveMongoTemplate: ReactiveMongoTemplate
): SharedFlatRepository {
    override fun get(query: Query): Flux<SharedFlat> =
        reactiveMongoTemplate.find(query, SharedFlatEntity::class.java)
            .map { it.toSharedFlat() }
}