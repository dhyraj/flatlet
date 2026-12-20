package com.iglooist.flatlet.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Domain model for a room/bed offered inside an already-occupied shared flat.
 *
 * This is the "sharing" counterpart of [Flatlet] (a whole independent unit): most
 * fields mean the same thing — see [Flatlet] for identity/provenance ids (`id`,
 * `actorId`, `postId`, `groupId`), [availability], [address], [area], [furnish],
 * [contacts], [images] and the audit timestamps. Fields specific to sharing:
 *
 * - [room]: how many places are free vs. total in the flat (defaults to 1 available,
 *   total unknown).
 * - [bathroom]: bathroom arrangement for the offered room (defaults to attached).
 * - [setupCost], [otherRecurringCosts]: one-time setup cost plus open-ended recurring
 *   charges, on top of the same [rent]/[maintenance]/[brokerage]/[deposit] cost fields
 *   a whole flat has.
 * - [preferences]: who the room is open to and house rules (see [SharingPreference]).
 */
data class SharedFlat(
    val id: String? = null,
    val actorId: String? = null,
    val postId: String? = null,
    val groupId: String? = null,
    val availability: LocalDate?,
    val address: Address?,
    val area: Area?,
    val room: Room = Room(),
    val bathroom: BathRoom = BathRoom.ATTACHED,
    val furnish: Furnish?,
    val rent: Money?,
    val maintenance: Money?,
    val setupCost: Money?,
    val brokerage: Money?,
    val deposit: Money?,
    val otherRecurringCosts: List<OtherRecurringCost>?,
    val preferences: SharingPreference,
    val contacts: List<String>?,
    val images: List<String>? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

/**
 * Places in a shared flat: [available] rooms/beds still open (defaults to 1), and
 * [total] places overall (`null` when the upstream data does not say).
 */
data class Room(
    val available: Int = 1,
    val total: Int? = null
)

/** Bathroom arrangement attached to an offered room in a shared flat. */
enum class BathRoom {
    ATTACHED,
    DEDICATED_OUTSIDE,
    SHARED;
}

/**
 * Occupant/house-rule preferences of a shared flat: accepted [gender]
 * (defaults to [Gender.CO_OP], i.e. no gender restriction), whether smoking
 * ([isSmokingAllowed], default off) and non-veg food ([isNonVegAllowed], default on)
 * are permitted.
 */
data class SharingPreference(
    val gender: Gender = Gender.CO_OP,
    val isSmokingAllowed: Boolean = false,
    val isNonVegAllowed: Boolean = true
)
