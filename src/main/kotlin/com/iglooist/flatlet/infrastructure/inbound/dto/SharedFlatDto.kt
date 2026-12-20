package com.iglooist.flatlet.infrastructure.inbound.dto

import com.iglooist.flatlet.domain.models.*
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Wire representation of a shared-flat listing returned by `GET /rh/v1/sharing/{city}`.
 *
 * Mirrors the domain `SharedFlat` with two differences: [id] is non-nullable
 * ([from] force-unwraps it, throwing `NullPointerException` for an unsaved domain
 * object), and the provenance ids `actorId`/`postId`/`groupId` are not exposed.
 * [preferences] is required (non-null), matching the domain type.
 *
 * [toSharedFlat] is the inverse mapping for symmetry/future write endpoints; it is
 * not called by any current handler because the API is read-only. Note it cannot
 * restore the provenance ids, which this DTO does not carry.
 */
data class SharedFlatDto(
    val id: String,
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
) {
    /** Copies this DTO into a domain `SharedFlat` (currently unused — API is read-only). */
    fun toSharedFlat(): SharedFlat {
        return SharedFlat(
            id = id,
            availability = availability,
            address = address,
            area = area,
            room = room,
            bathroom = bathroom,
            furnish = furnish,
            rent = rent,
            maintenance = maintenance,
            setupCost = setupCost,
            brokerage = brokerage,
            deposit = deposit,
            otherRecurringCosts = otherRecurringCosts,
            preferences = preferences,
            contacts = contacts,
            images = images,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        /**
         * Maps a domain `SharedFlat` to its wire form. Throws `NullPointerException`
         * if `sharedFlat.id` is null (via `!!`); provenance ids are dropped.
         */
        fun from(sharedFlat: SharedFlat): SharedFlatDto {
            return SharedFlatDto(
                id = sharedFlat.id!!,
                availability = sharedFlat.availability,
                address = sharedFlat.address,
                area = sharedFlat.area,
                room = sharedFlat.room,
                bathroom = sharedFlat.bathroom,
                furnish = sharedFlat.furnish,
                rent = sharedFlat.rent,
                maintenance = sharedFlat.maintenance,
                setupCost = sharedFlat.setupCost,
                brokerage = sharedFlat.brokerage,
                deposit = sharedFlat.deposit,
                otherRecurringCosts = sharedFlat.otherRecurringCosts,
                preferences = sharedFlat.preferences,
                contacts = sharedFlat.contacts,
                images = sharedFlat.images,
                createdAt = sharedFlat.createdAt,
                updatedAt = sharedFlat.updatedAt
            )
        }
    }
}
