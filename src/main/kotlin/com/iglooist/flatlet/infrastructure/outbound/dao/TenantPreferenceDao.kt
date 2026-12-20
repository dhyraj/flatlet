package com.iglooist.flatlet.infrastructure.outbound.dao

import com.iglooist.flatlet.domain.models.TenantPreference
import com.iglooist.flatlet.domain.repositories.TenantPreferenceRepository
import com.iglooist.flatlet.infrastructure.outbound.entities.TenantPreferenceEntity
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

/**
 * [TenantPreferenceRepository] adapter executing queries against the
 * `tenant_preference` collection — same pattern as `FlatletDao`:
 * `ReactiveMongoTemplate.find` with `TenantPreferenceEntity`, then map each document
 * to the domain `TenantPreference`. The returned [Flux] is cold — the query runs on
 * subscription.
 */
@Repository("tenantPreference")
class TenantPreferenceDao(
    @Autowired private val reactiveMongoTemplate: ReactiveMongoTemplate
): TenantPreferenceRepository {

    /** Runs [query] over `tenant_preference` documents and maps each hit to a domain `TenantPreference`. */
    override fun get(query: Query): Flux<TenantPreference> =
        reactiveMongoTemplate.find(query, TenantPreferenceEntity::class.java)
            .map { it.toTenantPreference() }
}
