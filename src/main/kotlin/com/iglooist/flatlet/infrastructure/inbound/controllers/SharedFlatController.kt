package com.iglooist.flatlet.infrastructure.inbound.controllers

import com.iglooist.flatlet.domain.helpers.SharedFlatHelper
import com.iglooist.flatlet.infrastructure.inbound.dto.SharedFlatDto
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
 * Read-only REST endpoint for shared-flat listings: `GET /rh/v1/sharing/{city}`.
 *
 * Same contract as `FlatletController`, backed by [SharedFlatHelper]: [locality]
 * narrows the search to one locality (absent = whole city), `page` defaults to `0`,
 * `size` defaults to the injected `api.get.page-size` (24 as configured in
 * `application.yaml`, `@Value` fallback 25 — note this controller declares a non-null
 * `size` defaulting to that value rather than `size ?: defaultPageSize`), and `sort`
 * accepts a MongoDB field path optionally prefixed with `-` for descending.
 *
 * (The handler method is still named `getFlatlet`, carried over from the flatlet
 * controller it was copied from.)
 *
 * Logging note: the trailing `logger.info { "Fetched ${it.count()} ..." }` interpolates
 * the `Mono<Long>` returned by `Flux.count()` (its `toString()`), not the actual element
 * count, so this line does not report how many flats were returned.
 */
@RestController
@RequestMapping("/rh/v1/sharing")
class SharedFlatController(
    @Value("\${api.get.page-size:25}") private val defaultPageSize: Int,
    @Autowired val sharedFlatHelper: SharedFlatHelper
) {

    private val logger = KotlinLogging.logger { }

    /**
     * Fetches shared flats for [city], narrowed to [locality] when given.
     * See the class KDoc for parameter semantics and defaults.
     */
    @GetMapping("/{city}")
    fun getFlatlet(
        @PathVariable city: String,
        @RequestParam(required = false) page: Int?,
        @RequestParam(required = false) size: Int = defaultPageSize,
        @RequestParam(required = false) sort: String?,
        @RequestParam(required = false) locality: String?
    ): Flux<SharedFlatDto> {
        logger.info { "Fetching shared flat data for city: $city & locality: $locality & page: $page & size: $size & sort: $sort" }

        return (locality?.let {
            sharedFlatHelper.getByLocality(locality, city, page ?: 0, sort, size).map {
                SharedFlatDto.from(it)
            }
        } ?: sharedFlatHelper.getByCity(city, page ?: 0, sort, size).map {
            SharedFlatDto.from(it)
        }
        ).also {
            logger.info { "Fetched ${it.count()} shared flats for city: $city" }
        }
    }
}
