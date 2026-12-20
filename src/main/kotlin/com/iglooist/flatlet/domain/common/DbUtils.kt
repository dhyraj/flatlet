package com.iglooist.flatlet.domain.common

import mu.KotlinLogging
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

/**
 * Shared helpers for building MongoDB queries / page requests.
 */
object DbUtils {

    /** Shared logger for this utility (logs every created [PageRequest] at INFO level). */
    val logger = KotlinLogging.logger {  }

    /**
     * Builds the [PageRequest] applied to a MongoDB `Query` (paging + optional sorting).
     *
     * Sort syntax: a leading `-` means descending on the remainder of the string
     * (e.g. `"-rent"` → `rent DESC`); any other non-null value sorts ascending by that
     * field (the field name is a MongoDB path, e.g. `"address.city"`); `null` → unsorted.
     * Paging is 0-based as per Spring Data (`page = 0` is the first page).
     *
     * No validation is performed: negative `page`/`size` values are rejected by
     * [PageRequest.of] with `IllegalArgumentException`.
     *
     * @param page 0-based page index.
     * @param size page size (items per page).
     * @param sort optional sort field, optionally prefixed with `-` for descending.
     */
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
