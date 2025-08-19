package com.example.minitravelplanner.APIs

/**
 * Minimal models for Amadeus Locations (reference-data/locations)
 * Keep nullable where fields may be absent for some results.
 */
data class CityResponse(
    val data: List<CityData> = emptyList(),
    val meta: Meta? = null
)

data class Meta(
    val count: Int? = null,
    val links: Links? = null
)

data class Links(
    val self: String? = null,
    val next: String? = null,
    val last: String? = null
)

/**
 * Represents either a CITY or AIRPORT depending on subType.
 * For your home list, you'll usually request subType=CITY.
 */
data class CityData(
    val type: String? = null,          // e.g., "location"
    val subType: String? = null,       // "CITY" or "AIRPORT"
    val name: String = "",             // Display name, e.g., "Paris"
    val detailedName: String? = null,  // e.g., "Paris, France"
    val iataCode: String? = null,      // e.g., "PAR" (city) or "CDG"/"ORY" (airport)
    val address: Address? = null,
    val geoCode: GeoCode? = null
)

data class Address(
    val cityName: String? = null,      // "Paris"
    val countryCode: String? = null    // "FR"
)

data class GeoCode(
    val latitude: Double? = null,
    val longitude: Double? = null
)
