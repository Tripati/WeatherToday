package com.weathertoday.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val adminRegion: String?,
    val deviceLocation: Boolean = false
) {
    val coordinates: String get() = "$latitude,$longitude"
}

val Bengaluru = City(0, "Bengaluru", 12.9716, 77.5946, "India", "Karnataka")
val popularCities = listOf(
    Bengaluru,
    City(1, "Mumbai", 19.076, 72.8777, "India", "Maharashtra"),
    City(2, "London", 51.50853, -0.12574, "United Kingdom", "England"),
    City(3, "New York", 40.7128, -74.006, "United States", "New York")
)
