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
