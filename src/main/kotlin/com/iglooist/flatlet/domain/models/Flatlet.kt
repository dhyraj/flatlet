package com.iglooist.flatlet.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Domain model for a whole independent flat/unit offered for rent (a "flatlet").
 *
 * Pure data holder with no behaviour: this type is the shape used inside the domain
 * layer, mapped from [com.iglooist.flatlet.infrastructure.outbound.entities.FlatletEntity]
 * on the way out of MongoDB and to `FlatletDto` at the REST boundary.
 *
 * Field groups:
 * - identity/provenance: [id] (Mongo `_id`, nullable until persisted/fetched),
 *   [actorId], [postId], [groupId] — identifiers of the upstream actor/post/group this
 *   listing originated from, carried through unchanged.
 * - listing facts: [availability] (date the unit is available from), [address], [area],
 *   [bhk] (bedroom-hall-kitchen configuration as a free-form string, e.g. `"2BHK"` — not
 *   validated against an enum), [furnish].
 * - costs, all [Money] and any of which may be absent (`null`) in stored data:
 *   [rent], [maintenance], [brokerage], [deposit].
 * - presentation: [contacts] (contact strings as stored), [images] (image references
 *   as stored), and the [createdAt]/[updatedAt] audit timestamps, defaulting to "now"
 *   at construction time.
 */
data class Flatlet(
    val id: String? = null,
    val actorId: String? = null,
    val postId: String? = null,
    val groupId: String? = null,
    val availability: LocalDate?,
    val address: Address?,
    val area: Area?,
    val bhk: String?,
    val furnish: Furnish?,
    val rent: Money?,
    val maintenance: Money?,
    val brokerage: Money?,
    val deposit: Money?,
    val contacts: List<String>?,
    val images: List<String>? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

/**
 * Floor area of a listing. [unit] defaults to `"sqft"` because that is the unit used by
 * upstream data; it stays a free-form string rather than an enum.
 */
data class Area(
    val value: Int,
    val unit: String = "sqft"
)

/**
 * An extra recurring cost attached to a listing, identified by a free-form [key]
 * (e.g. `"electricity"`, `"water"`) with its [cost]. Used by shared-flat listings.
 */
data class OtherRecurringCost(
    val key: String,
    val cost: Money?
)

/** Occupant gender this listing is open to; [CO_OP] means mixed/co-operative occupancy. */
enum class Gender {
    MALE,
    FEMALE,
    CO_OP
}

/**
 * Postal address of a listing. Every component is nullable because upstream documents
 * frequently omit parts of an address; the city/locality components are the ones the
 * search APIs filter on (see `DbFieldConstant`: `address.city`, `address.famousLocality`).
 * [pin] is the numeric PIN/ZIP code as stored.
 */
data class Address(
    val street: String?,
    val landmark: String?,
    val subLocality: String?,
    val locality: String?,
    val city: String?,
    val state: String?,
    val pin: Int?,
)

/** Furnishing level of a unit: fully furnished, semi-furnished, or unfurnished. */
enum class Furnish {
    FULLY_FURNISHED,
    SEMI_FURNISHED,
    UNFURNISHED
}
