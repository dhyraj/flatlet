package com.iglooist.flatlet.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

data class TenantPreference(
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
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)


data class Budget(
    val min: Money = Money(0),
    val max: Money?
)

enum class Ownership {
    SHARED,
    PRIVATE,
}
