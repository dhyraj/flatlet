package com.iglooist.flatlet.infrastructure.inbound.controllers

import com.iglooist.flatlet.domain.helpers.FlatletHelper
import com.iglooist.flatlet.infrastructure.inbound.dto.FlatletDto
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
 * Read-only REST endpoint for whole-flat listings: `GET /rh/v1/flatlet/{city}`.
 *
 * Delegates query construction to [FlatletHelper] and maps domain objects to
 * `FlatletDto` for the wire. All parameters are optional query params except `city`:
 * - `locality` — when present, restricts results to that locality within the city;
 *   when absent, the whole city is searched.
 * - `page` — 0-based page index (default `0`); `size` — items per page (default:
 *   `api.get.page-size` from `application.yaml`, 24 as configured; `@Value` fallback 25).
 * - `sort` — MongoDB field path, optionally prefixed with `-` for descending
 *   (see `DbUtils.createPageRequest`).
 *
 * The response is a streamed JSON array (`Flux`), not a paged envelope: clients infer
 * "more pages" by requesting the next `page` until an empty/short array comes back.
 *
 * Logging note: the trailing `logger.info { "Fetched ${it.count()} ..." }` interpolates
 * the `Mono<Long>` returned by `Flux.count()` (its `toString()`), not the actual element
 * count, so this line does not report how many flats were returned.
 */
@RestController
@RequestMapping("/rh/v1/flatlet")
class FlatletController(
    @Value("\${api.get.page-size:25}") private val defaultPageSize: Int,
    @Autowired private val flatletHelper: FlatletHelper
) {
    private val logger = KotlinLogging.logger { }

    /**
     * Fetches flatlets for [city], narrowed to [locality] when given.
     * See the class KDoc for parameter semantics and defaults.
     */
    @GetMapping("/{city}")
    fun getFlatlet(
        @PathVariable city: String,
        @RequestParam(required = false) page: Int?,
        @RequestParam(required = false) size: Int?,
        @RequestParam(required = false) sort: String?,
        @RequestParam(required = false) locality: String?
    ): Flux<FlatletDto> {
        logger.info { "Fetching flatlet data for city: $city & locality: $locality" }

        return (locality?.let {
            flatletHelper.getByLocality(locality, city, page ?: 0, sort, size ?: defaultPageSize).map {
                FlatletDto.from(it)
            }
        } ?: flatletHelper.getByCity(city, page ?: 0, sort, size ?: defaultPageSize).map {
            FlatletDto.from(it)
        }
        ).also {
            logger.info { "Fetched ${it.count()} shared flats for city: $city" }
        }
    }

}
