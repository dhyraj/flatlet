package com.iglooist.flatlet.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Domain model for a *demand-side* record: what a prospective tenant (a "seeker") is
 * looking for, as opposed to a flat being offered. This is the listing shape behind
 * the `/rh/v1/seeker` search endpoint.
 *
 * Identity/provenance fields (`id`, `actorId`, `postId`, `groupId`), [availability],
 * [furnish], [contacts] and the audit timestamps mean the same as on [Flatlet].
 * Demand-specific fields:
 *
 * - [addresses]: preferred locations, searched on city and locality like supply-side
 *   listings (note the plural — a seeker may accept several areas).
 * - [sharingPreference]: accepted occupant gender and house rules, same type as a
 *   shared flat's preferences.
 * - [budget]: acceptable rent range (see [Budget]).
 * - [ownership]: whether the seeker wants a [Ownership.SHARED] room or a
 *   [Ownership.PRIVATE] whole unit.
 * - [bedrooms]: desired bedroom count, defaults to 1.
 */
data class TenantPreference(
    val id: String? = null,
    val actorId: String? = null,
    val postId: String? = null,
    val groupId: String? = null,
    val availability: LocalDate?,
    val addresses: List<Address>?,
    val sharingPreference: SharingPreference?,
    val budget: Budget?,
    val ownership: Ownership?,
    val bedrooms: Int = 1,
    val furnish: Furnish?,
    val contacts: List<String>? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

/**
 * Rent range a seeker can accept: [min] (defaults to `Money(0)`, i.e. no floor) and
 * [max] (`null` means open-ended / unspecified).
 */
data class Budget(
    val min: Money = Money(0),
    val max: Money?
)

/** Whether a seeker wants to share a flat or rent a private (whole) unit. */
enum class Ownership {
    SHARED,
    PRIVATE,
}
