package com.example.minitravelplanner.APIs

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface AmadeusFlightsApi {
    @GET("v2/shopping/flight-offers")
    suspend fun searchFlightOffers(
        @Header("Authorization") bearerToken: String,
        @Query("originLocationCode") originIata: String,       // e.g., "YYZ"
        @Query("destinationLocationCode") destIata: String,    // e.g., "CDG"
        @Query("departureDate") departureDate: String,         // "YYYY-MM-DD"
        @Query("returnDate") returnDate: String? = null,       // for round trip
        @Query("adults") adults: Int = 1,
        @Query("currencyCode") currency: String? = null,       // e.g., "CAD"
        @Query("nonStop") nonStop: Boolean? = null,
        @Query("max") max: Int = 20
    ): FlightOffersResponse
}

data class FlightOffersResponse(val data: List<FlightOffer> = emptyList())

data class FlightOffer(
    val price: Price?,
    val itineraries: List<Itinerary> = emptyList()
)

data class Price(
    val currency: String?,
    val total: String?,       // string in API; we’ll parse to BigDecimal
    val base: String?
)

data class Itinerary(
    val segments: List<Segment> = emptyList()
)

data class Segment(
    val departure: Endpoint,
    val arrival: Endpoint,
    val carrierCode: String?
)
data class Endpoint(val iataCode: String?, val at: String?)
