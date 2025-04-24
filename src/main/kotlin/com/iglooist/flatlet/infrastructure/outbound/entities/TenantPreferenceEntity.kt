package com.iglooist.flatlet.infrastructure.outbound.entities

import com.iglooist.flatlet.domain.models.*
import com.iglooist.flatlet.infrastructure.outbound.common.DbConstant.TENANT_COLLECTION_NAME
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDate
import java.time.LocalDateTime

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
