package com.iglooist.flatlet.infrastructure.inbound.dto

import com.iglooist.flatlet.domain.models.*
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Wire representation of a tenant ("seeker") preference record returned by
 * `GET /rh/v1/seeker/{city}`.
 *
 * Field-for-field mirror of the domain `TenantPreference`, except [id] is
 * non-nullable: [from] force-unwraps the domain id, throwing `NullPointerException`
 * for a domain object whose id is null (persisted documents always have one).
 *
 * [toTenantPreference] is the inverse mapping for symmetry/future write endpoints;
 * it is not called by any current handler because the API is read-only.
 */
data class TenantPreferenceDto(
    val id: String,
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
){
    /** Copies this DTO into a domain `TenantPreference` (currently unused — API is read-only). */
    fun toTenantPreference(): TenantPreference {
        return TenantPreference(
            id = id,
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
         * Maps a domain `TenantPreference` to its wire form. Throws
         * `NullPointerException` if `tenantPreference.id` is null (via `!!`).
         */
        fun from(tenantPreference: TenantPreference): TenantPreferenceDto {
            return TenantPreferenceDto(
                id = tenantPreference.id!!,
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
