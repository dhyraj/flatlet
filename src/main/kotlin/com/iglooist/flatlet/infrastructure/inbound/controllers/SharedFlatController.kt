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

@RestController
@RequestMapping("/rh/v1/sharing")
class SharedFlatController(
    @Value("\${api.get.page-size:25}") private val defaultPageSize: Int,
    @Autowired val sharedFlatHelper: SharedFlatHelper
) {

    private val logger = KotlinLogging.logger { }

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