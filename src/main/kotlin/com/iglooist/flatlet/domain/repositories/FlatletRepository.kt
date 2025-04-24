package com.iglooist.flatlet.domain.repositories

import com.iglooist.flatlet.domain.models.Flatlet
import org.springframework.data.mongodb.core.query.Query
import reactor.core.publisher.Flux

interface FlatletRepository {
    fun get(query: Query): Flux<Flatlet>
}