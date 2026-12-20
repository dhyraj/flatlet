package com.iglooist.flatlet.infrastructure.outbound.entities

import com.iglooist.flatlet.domain.models.*
import com.iglooist.flatlet.infrastructure.outbound.common.DbConstant.TENANT_COLLECTION_NAME
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * MongoDB document for the `tenant_preference` collection — the stored shape of a
 * tenant/seeker preference record, field-for-field identical to the domain
 * `TenantPreference` (unlike the other two entities, [createdAt]/[updatedAt] have no
 * defaults here and must be supplied by whoever constructs the document).
 *
 * [toTenantPreference] is used on every read by `TenantPreferenceDao`; it
 * force-unwraps [id]. [from] is the inverse mapping — it does **not** copy the domain
 * object's `id` (entity is left id-less, as for a not-yet-persisted document) and is
 * currently unused because the API has no write paths.
 *
 * Note the plural [addresses]: seeker documents store a *list* of preferred addresses,
 * while the search helpers query the singular `address.city` / `address.famousLocality`
 * paths — see `TenantPreferenceHelper` KDoc.
 */
@Document(collection = TENANT_COLLECTION_NAME)
data class TenantPreferenceEntity(
    @Id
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
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    /** Maps this document to the domain `TenantPreference`. Throws `NullPointerException` if [id] is null. */
    fun toTenantPreference(): TenantPreference {
        return TenantPreference(
            id = id!!,
            actorId = actorId,
            postId = postId,
            groupId = groupId,
            availability = availability,
            addresses = addresses,
            sharingPreference = sharingPreference,
            budget = budget,
            ownership = ownership,
            bedrooms = bedrooms,
            furnish = furnish,
            contacts = contacts,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        /**
         * Maps a domain `TenantPreference` to a document. The domain `id` is intentionally
         * not copied (see class KDoc); currently unused — there are no write paths yet.
         */
        fun from(tenantPreference: TenantPreference): TenantPreferenceEntity {
            return TenantPreferenceEntity(
                actorId = tenantPreference.actorId,
                postId = tenantPreference.postId,
                groupId = tenantPreference.groupId,
                availability = tenantPreference.availability,
                addresses = tenantPreference.addresses,
                sharingPreference = tenantPreference.sharingPreference,
                budget = tenantPreference.budget,
                ownership = tenantPreference.ownership,
                bedrooms = tenantPreference.bedrooms,
                furnish = tenantPreference.furnish,
                contacts = tenantPreference.contacts,
                createdAt = tenantPreference.createdAt,
                updatedAt = tenantPreference.updatedAt
            )
        }
    }
}
