package com.iglooist.flatlet.domain.helpers

import com.iglooist.flatlet.domain.common.CityUtils
import com.iglooist.flatlet.domain.common.DbFieldConstant.ADDRESS_CITY
import com.iglooist.flatlet.domain.common.DbFieldConstant.ADDRESS_LOCALITY
import com.iglooist.flatlet.domain.common.DbUtils.createPageRequest
import com.iglooist.flatlet.domain.models.Flatlet
import com.iglooist.flatlet.domain.repositories.FlatletRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.isEqualTo
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux

/**
 * Builds the MongoDB queries behind the flatlet search endpoints and runs them via
 * [FlatletRepository] (dependency-inverted: the concrete DAO lives in
 * `infrastructure.outbound`).
 *
 * Despite the name, this is a query service (`@Service`), not a static utility.
 * The three helpers (flatlet / shared-flat / tenant-preference) follow this same
 * pattern with only the repository and return type differing.
 */
@Service
class FlatletHelper(
    @Autowired val flatletRepository: FlatletRepository
) {
    /**
     * Whole flats in one locality of a city: `address.famousLocality == locality`
     * (exact, case-sensitive) AND `address.city` in the spelling variants from
     * [CityUtils.getCityNames], paged/sorted per [DbUtils.createPageRequest] rules.
     *
     * @param page 0-based page index, `size` items per page, `sort` as in
     *             [DbUtils.createPageRequest] (`"-field"` = descending).
     * @return cold [Flux] of matches — no query runs until subscribed to.
     */
    fun getByLocality(locality: String, city: String, page: Int = 0, sort: String? = null, size: Int = 25): Flux<Flatlet> {
        val query = Query()

        query.addCriteria(
            Criteria.where(ADDRESS_LOCALITY).isEqualTo(locality)
                .and(ADDRESS_CITY).`in`(CityUtils.getCityNames(city))
        )

        val pageRequest = createPageRequest(page, size, sort)
        query.with(pageRequest)

        return flatletRepository.get(query)
    }

    /**
     * Whole flats anywhere in a city: like [getByLocality] but without the locality
     * criterion — only `address.city` must match one of the [CityUtils] variants.
     */
    fun getByCity(city: String, page: Int = 0, sort: String? = null, size: Int = 25): Flux<Flatlet> {
        val query = Query()

        query.addCriteria(
            Criteria.where(ADDRESS_CITY).`in`(CityUtils.getCityNames(city))
        )

        val pageRequest = createPageRequest(page, size, sort)
        query.with(pageRequest)

        return flatletRepository.get(query)
    }
}
