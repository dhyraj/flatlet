package com.iglooist.flatlet.domain.models

data class Money(
    val amount: Int,
    val currency: String = "INR"
) {
    companion object {
        fun fromMap(json: Map<String, Any?>): Money? {
            return json["amount"]?.toString()?.toInt()?.let {
                Money(
                    amount = it,
                    currency = json["currency"]?.toString() ?: "INR"
                )
            }
        }
    }
}