package com.iglooist.flatlet.domain.models

/**
 * A monetary amount used for every cost in the domain (rent, deposit, budget bounds, …).
 *
 * [amount] is a whole number in [currency] units (no minor-unit/paisa handling);
 * [currency] defaults to `"INR"`. Instances are stored embedded inside listing
 * documents, so this type must remain a plain data holder matching the stored shape.
 */
data class Money(
    val amount: Int,
    val currency: String = "INR"
) {
    companion object {
        /**
         * Builds a [Money] from a loosely-typed map (raw JSON/Mongo document shape)
         * with `"amount"` and optional `"currency"` keys.
         *
         * `amount` is parsed via `toString().toInt()`, so non-integer values (e.g.
         * `"15000.50"`) throw `NumberFormatException`. Returns `null` when `amount`
         * is absent or `null`; a missing `currency` defaults to `"INR"`.
         *
         * Note: currently unused by the reactive MongoDB mapping — kept as a utility
         * for ingesting raw-map documents.
         */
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
