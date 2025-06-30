package com.iglooist.flatlet.domain.common

import mu.KotlinLogging
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

object DbUtils {

    val logger = KotlinLogging.logger {  }
    fun createPageRequest(page: Int, size: Int, sort: String?): PageRequest {
        return when {
            sort == null -> PageRequest.of(page, size)
            sort.startsWith("-") -> PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sort.substring(1)))
            else -> PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, sort))
        }.also {
            logger.info("Created PageRequest: request=$it")
        }
    }
}