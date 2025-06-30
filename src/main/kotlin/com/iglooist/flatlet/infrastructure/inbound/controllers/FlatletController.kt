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

@RestController
@RequestMapping("/rh/v1/flatlet")
class FlatletController(
    @Value("\${api.get.page-size:25}") private val defaultPageSize: Int,
    @Autowired private val flatletHelper: FlatletHelper
) {
    private val logger = KotlinLogging.logger { }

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