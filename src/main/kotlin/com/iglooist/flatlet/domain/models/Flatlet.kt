package com.iglooist.flatlet.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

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

data class Area(
    val value: Int,
    val unit: String = "sqft"
)

data class OtherRecurringCost(
    val key: String,
    val cost: Money?
)

enum class Gender {
    MALE,
    FEMALE,
    CO_OP
}

data class Address(
    val street: String?,
    val landmark: String?,
    val subLocality: String?,
    val locality: String?,
    val city: String?,
    val state: String?,
    val pin: Int?,
)

enum class Furnish {
    FULLY_FURNISHED,
    SEMI_FURNISHED,
    UNFURNISHED
}

