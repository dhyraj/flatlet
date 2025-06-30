package com.iglooist.flatlet.domain.common

object CityUtils {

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