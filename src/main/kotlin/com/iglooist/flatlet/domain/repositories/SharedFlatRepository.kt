package com.iglooist.flatlet.domain.repositories

import com.iglooist.flatlet.domain.models.SharedFlat
import org.springframework.data.mongodb.core.query.Query
import reactor.core.publisher.Flux

interface SharedFlatRepository {
    fun get(query: Query): Flux<SharedFlat>
}