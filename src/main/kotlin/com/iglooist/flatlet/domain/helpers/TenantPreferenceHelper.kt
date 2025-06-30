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

@Service
class TenantPreferenceHelper(
    @Autowired val tenantPreferenceRepository: TenantPreferenceRepository
) {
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