package com.iglooist.flatlet.infrastructure.outbound.entities

import com.iglooist.flatlet.domain.models.*
import com.iglooist.flatlet.infrastructure.outbound.common.DbConstant.SHARED_FLAT_COLLECTION_NAME
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * MongoDB document for the `shared_flat` collection — the stored shape of a
 * shared-flat listing, field-for-field identical to the domain `SharedFlat`
 * (including the provenance ids, unlike `SharedFlatDto` which drops them).
 *
 * [toSharedFlat] is used on every read by `SharedFlatDao`; it force-unwraps [id].
 * [from] is the inverse mapping — it does **not** copy the domain object's `id`
 * (entity is left id-less, as for a not-yet-persisted document) and is currently
 * unused because the API has no write paths.
 */
@Document(collection = SHARED_FLAT_COLLECTION_NAME)
data class SharedFlatEntity(
    @Id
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
) {
    /** Maps this document to the domain `SharedFlat`. Throws `NullPointerException` if [id] is null. */
    fun toSharedFlat(): SharedFlat {
        return SharedFlat(
            id = id!!,
            actorId = actorId,
            postId = postId,
            groupId = groupId,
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
         * Maps a domain `SharedFlat` to a document. The domain `id` is intentionally not
         * copied (see class KDoc); currently unused — there are no write paths yet.
         */
        fun from(sharedFlat: SharedFlat): SharedFlatEntity {
            return SharedFlatEntity(
                actorId = sharedFlat.actorId,
                postId = sharedFlat.postId,
                groupId = sharedFlat.groupId,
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
