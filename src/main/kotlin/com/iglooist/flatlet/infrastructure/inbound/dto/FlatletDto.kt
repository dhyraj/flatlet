package com.iglooist.flatlet.infrastructure.inbound.dto

import com.iglooist.flatlet.domain.models.Address
import com.iglooist.flatlet.domain.models.Area
import com.iglooist.flatlet.domain.models.Flatlet
import com.iglooist.flatlet.domain.models.Furnish
import com.iglooist.flatlet.domain.models.Money
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Wire representation of a whole-flat listing returned by `GET /rh/v1/flatlet/{city}`.
 *
 * Field-for-field mirror of the domain `Flatlet`, except [id] is non-nullable:
 * [from] force-unwraps the domain id, so a domain object with `id == null` throws
 * `NullPointerException` here (in practice every persisted document has an `_id`).
 * Nested values (`Address`, `Area`, `Money`, …) are the domain types themselves,
 * serialised directly by Jackson.
 *
 * [toFlatlet] is the inverse mapping for symmetry/future write endpoints; it is not
 * called by any current handler because the API is read-only.
 */
data class FlatletDto(
    val id: String,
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
) {
    /** Copies this DTO into a domain [Flatlet] (currently unused — API is read-only). */
    fun toFlatlet(): Flatlet {
        return Flatlet(
            id = id,
            actorId = actorId,
            postId = postId,
            groupId = groupId,
            availability = availability,
            address = address,
            area = area,
            bhk = bhk,
            furnish = furnish,
            rent = rent,
            maintenance = maintenance,
            brokerage = brokerage,
            deposit = deposit,
            contacts = contacts,
            images = images,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        /**
         * Maps a domain [Flatlet] to its wire form. Throws `NullPointerException`
         * if `flatlet.id` is null (via `!!`).
         */
        fun from(flatlet: Flatlet): FlatletDto {
            return FlatletDto(
                id = flatlet.id!!,
                actorId = flatlet.actorId,
                postId = flatlet.postId,
                groupId = flatlet.groupId,
                availability = flatlet.availability,
                address = flatlet.address,
                area = flatlet.area,
                bhk = flatlet.bhk,
                furnish = flatlet.furnish,
                rent = flatlet.rent,
                maintenance = flatlet.maintenance,
                brokerage = flatlet.brokerage,
                deposit = flatlet.deposit,
                contacts = flatlet.contacts,
                images = flatlet.images,
                createdAt = flatlet.createdAt,
                updatedAt = flatlet.updatedAt
            )
        }
    }
}
