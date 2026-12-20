package com.iglooist.flatlet.domain.common

/**
 * Expands a user-supplied city name into the list of stored spellings to match against.
 *
 * City values in MongoDB are stored as free-text strings with inconsistent casing/spelling,
 * so lookups use an `IN` criteria over the variants returned here. Matching is still
 * case-sensitive: a document only matches if its stored `address.city` equals one variant.
 *
 * Behaviour by input (comparison is case-insensitive on the input):
 * - `"bangalore"` / `"bengaluru"` → both names in Title-case, lower-case and UPPER-case
 *   (the only city given alias/case variants, because upstream data uses both names).
 * - `"chennai"`, `"hyderabad"`, `"mumbai"`, `"delhi"`, `"kolkata"` → single Title-case form.
 * - any other city → the input with its first letter capitalised (legacy `capitalize()`).
 * - `null` → empty list, which makes an `IN` query match nothing.
 *
 * Known limitation: outside Bangalore/Bengaluru, rows stored in a different casing
 * (e.g. `"MUMBAI"` or `"mumbai"`) will not be found.
 */
object CityUtils {

    /**
     * @param city city name as supplied by the caller, may be `null`.
     * @return stored `address.city` spellings to try, never `null`.
     */
    fun getCityNames(city: String?): List<String> {
        return when (city?.lowercase()) {
            "bangalore", "bengaluru" -> listOf("Bangalore", "Bengaluru", "Bangalore".lowercase(), "Bengaluru".lowercase(), "Bangalore".uppercase(), "Bengaluru".uppercase())
            "chennai" -> listOf("Chennai")
            "hyderabad" -> listOf("Hyderabad")
            "mumbai" -> listOf("Mumbai")
            "delhi" -> listOf("Delhi")
            "kolkata" -> listOf("Kolkata")
            else -> listOfNotNull(city?.capitalize())
        }
    }
}
