package com.iglooist.flatlet.domain.repositories

import com.iglooist.flatlet.domain.models.TenantPreference
import org.springframework.data.mongodb.core.query.Query
import reactor.core.publisher.Flux

interface TenantPreferenceRepository {
    fun get(query: Query): Flux<TenantPreference>
}