package com.iglooist.flatlet.domain.helpers

import com.iglooist.flatlet.domain.common.CityUtils
import com.iglooist.flatlet.domain.common.DbFieldConstant.ADDRESS_CITY
import com.iglooist.flatlet.domain.common.DbFieldConstant.ADDRESS_LOCALITY
import com.iglooist.flatlet.domain.common.DbUtils.createPageRequest
import com.iglooist.flatlet.domain.models.TenantPreference
import com.iglooist.flatlet.domain.repositories.TenantPreferenceRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.isEqualTo
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux

/**
 * Builds the MongoDB queries behind the tenant-seeker search endpoint and runs them via
 * [TenantPreferenceRepository] (the concrete DAO lives in `infrastructure.outbound`).
 *
 * Despite the name, this is a query service (`@Service`), not a static utility.
 * Identical in shape to `FlatletHelper` / `SharedFlatHelper`, except [getByCity]
 * takes nullable `page`/`size` (see its note).
 */
@Service
class TenantPreferenceHelper(
    @Autowired val tenantPreferenceRepository: TenantPreferenceRepository
) {
    /**
     * Seeker preferences in one locality of a city: `address.famousLocality == locality`
     * (exact, case-sensitive) AND `address.city` in the spelling variants from
     * [CityUtils.getCityNames] — note the stored seeker documents keep their (possibly
     * several) preferred addresses under the `addresses` array, yet this query still
     * targets the singular `address.*` paths shared with the other helpers.
     * Paged/sorted per [DbUtils.createPageRequest] rules.
     *
     * @param page 0-based page index, `size` items per page, `sort` as in
     *             [DbUtils.createPageRequest] (`"-field"` = descending).
     * @return cold [Flux] of matches — no query runs until subscribed to.
     */
    fun getByLocality(locality: String, city: String, page: Int = 0, sort: String? = null, size: Int = 25): Flux<TenantPreference> {
        val query = Query()

        query.addCriteria(
            Criteria.where(ADDRESS_LOCALITY).isEqualTo(locality)
                .and(ADDRESS_CITY).`in`(CityUtils.getCityNames(city))
        )

        val pageRequest = createPageRequest(page, size, sort)
        query.with(pageRequest)

        return tenantPreferenceRepository.get(query)
    }

    /**
     * Seeker preferences anywhere in a city: like [getByLocality] but without the locality
     * criterion — only `address.city` must match one of the [CityUtils] variants.
     *
     * Unlike the other helpers, `page`/`size` are nullable here and are force-unwrapped
     * (`!!`), so passing `null` throws `NullPointerException`. The REST controller
     * always supplies defaults, so this is only reachable by direct Java/Kotlin callers.
     */
    fun getByCity(city: String, page: Int? = 0, sort: String? = null, size: Int? = 25): Flux<TenantPreference> {
        val query = Query()

        query.addCriteria(
            Criteria.where(ADDRESS_CITY).`in`(CityUtils.getCityNames(city))
        )

        val pageRequest = createPageRequest(page!!, size!!, sort)
        query.with(pageRequest)

        return tenantPreferenceRepository.get(query)
    }
}
