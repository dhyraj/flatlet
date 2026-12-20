package com.iglooist.flatlet.domain.helpers

import com.iglooist.flatlet.domain.common.CityUtils
import com.iglooist.flatlet.domain.common.DbFieldConstant.ADDRESS_CITY
import com.iglooist.flatlet.domain.common.DbFieldConstant.ADDRESS_LOCALITY
import com.iglooist.flatlet.domain.common.DbUtils.createPageRequest
import com.iglooist.flatlet.domain.models.SharedFlat
import com.iglooist.flatlet.domain.repositories.SharedFlatRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.isEqualTo
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux

/**
 * Builds the MongoDB queries behind the shared-flat search endpoints and runs them via
 * [SharedFlatRepository] (the concrete DAO lives in `infrastructure.outbound`).
 *
 * Despite the name, this is a query service (`@Service`), not a static utility.
 * Identical in shape to `FlatletHelper` / `TenantPreferenceHelper`.
 */
@Service
class SharedFlatHelper(
    @Autowired val sharedFlatRepository: SharedFlatRepository
) {
    /**
     * Shared flats in one locality of a city: `address.famousLocality == locality`
     * (exact, case-sensitive) AND `address.city` in the spelling variants from
     * [CityUtils.getCityNames], paged/sorted per [DbUtils.createPageRequest] rules.
     *
     * @param page 0-based page index, `size` items per page, `sort` as in
     *             [DbUtils.createPageRequest] (`"-field"` = descending).
     * @return cold [Flux] of matches — no query runs until subscribed to.
     */
    fun getByLocality(locality: String, city: String, page: Int = 0, sort: String? = null, size: Int = 25): Flux<SharedFlat> {
        val query = Query()

        query.addCriteria(
            Criteria.where(ADDRESS_LOCALITY).isEqualTo(locality)
                .and(ADDRESS_CITY).`in`(CityUtils.getCityNames(city))
        )

        val pageRequest = createPageRequest(page, size, sort)
        query.with(pageRequest)

        return sharedFlatRepository.get(query)
    }

    /**
     * Shared flats anywhere in a city: like [getByLocality] but without the locality
     * criterion — only `address.city` must match one of the [CityUtils] variants.
     */
    fun getByCity(city: String, page: Int = 0, sort: String? = null, size: Int = 25): Flux<SharedFlat> {
        val query = Query()

        query.addCriteria(
            Criteria.where(ADDRESS_CITY).`in`(CityUtils.getCityNames(city))
        )

        val pageRequest = createPageRequest(page, size, sort)
        query.with(pageRequest)

        return sharedFlatRepository.get(query)
    }
}
