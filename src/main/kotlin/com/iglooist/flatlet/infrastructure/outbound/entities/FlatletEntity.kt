package com.iglooist.flatlet.infrastructure.outbound.entities

import com.iglooist.flatlet.domain.models.Address
import com.iglooist.flatlet.domain.models.Area
import com.iglooist.flatlet.domain.models.Flatlet
import com.iglooist.flatlet.domain.models.Furnish
import com.iglooist.flatlet.domain.models.Money
import com.iglooist.flatlet.infrastructure.outbound.common.DbConstant.FLATLET_COLLECTION_NAME
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * MongoDB document for the `flat_let` collection (see `DbConstant`) — the stored shape
 * of a whole-flat listing, field-for-field identical to the domain `Flatlet`.
 *
 * Keeping a separate entity type (instead of persisting the domain class directly)
 * keeps storage concerns (`@Document`, `@Id`) out of the domain layer. Nested values
 * reuse the domain types (`Address`, `Area`, `Money`, `Furnish`) and are stored embedded.
 *
 * [toFlatlet] is used on every read by `FlatletDao`; it force-unwraps [id], so a
 * document without `_id` would throw. [from] is the inverse mapping — note it does
 * **not** copy the domain object's `id` (the entity is left id-less, as for a not-yet
 * -persisted document) and is currently unused because the API has no write paths.
 */
@Document(collection = FLATLET_COLLECTION_NAME)
data class FlatletEntity(
    @Id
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
) {
    /** Maps this document to the domain `Flatlet`. Throws `NullPointerException` if [id] is null. */
    fun toFlatlet(): Flatlet {
        return Flatlet(
            id = id!!,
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
         * Maps a domain `Flatlet` to a document. The domain `id` is intentionally not
         * copied (see class KDoc); currently unused — there are no write paths yet.
         */
        fun from(flatlet: Flatlet): FlatletEntity {
            return FlatletEntity(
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
