package com.iglooist.flatlet.infrastructure.inbound.controllers

import com.iglooist.flatlet.domain.helpers.TenantPreferenceHelper
import com.iglooist.flatlet.infrastructure.inbound.dto.TenantPreferenceDto
import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux


/**
 * Read-only REST endpoint for tenant ("seeker") preferences: `GET /rh/v1/seeker/{city}`.
 *
 * Contract mirrors the flatlet/sharing controllers (`page` default `0`, `size` default
 * `api.get.page-size` — 24 as configured, `@Value` fallback 25 — `sort` = MongoDB field
 * path, `-` prefix for descending), with one difference: `locality` is declared
 * `required = true`, so Spring rejects the request with 400 when it is missing and the
 * city-wide [TenantPreferenceHelper.getByCity] fallback branch below is unreachable
 * through this endpoint as currently bound. Clients must always pass `locality`.
 *
 * (The handler method is named `getFlatlet`, carried over from the flatlet controller.)
 */
@RestController
@RequestMapping("/rh/v1/seeker")
class TenantPreferenceController(
    @Value("\${api.get.page-size:25}") private val defaultPageSize: Int,
    @Autowired private val tenantPreferenceHelper: TenantPreferenceHelper
) {


    private val logger = KotlinLogging.logger { }

    /**
     * Fetches seeker preferences for [city] in [locality] (required — see class KDoc).
     * See the class KDoc for parameter semantics and defaults.
     */
    @GetMapping("/{city}")
    fun getFlatlet(
        @PathVariable city: String,
        @RequestParam(required = false) page: Int?,
        @RequestParam(required = false) size: Int?,
        @RequestParam(required = false) sort: String?,
        @RequestParam(required = true) locality: String?
    ): Flux<TenantPreferenceDto> {
        logger.info { "Fetching tenants data for city: $city & locality: $locality" }

        return locality?.let { lty ->
             tenantPreferenceHelper.getByLocality(lty, city, page ?: 0, sort, size ?: defaultPageSize).map {
                TenantPreferenceDto.from(it)
            }
        } ?: tenantPreferenceHelper.getByCity(city, page ?: 0, sort, size ?: defaultPageSize).map {
                TenantPreferenceDto.from(it)
            }

    }
}
