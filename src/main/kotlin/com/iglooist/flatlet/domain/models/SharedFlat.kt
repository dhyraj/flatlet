package com.iglooist.flatlet.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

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

data class Room(
    val available: Int = 1,
    val total: Int? = null
)

enum class BathRoom {
    ATTACHED,
    DEDICATED_OUTSIDE,
    SHARED;
}

data class SharingPreference(
    val gender: Gender = Gender.CO_OP,
    val isSmokingAllowed: Boolean = false,
    val isNonVegAllowed: Boolean = true
)
