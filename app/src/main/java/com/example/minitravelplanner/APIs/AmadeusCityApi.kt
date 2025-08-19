package com.example.minitravelplanner.APIs

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface AmadeusCityApi {

    /**
     * Amadeus Locations (City/Airport) search
     *
     * Examples:
     *   keyword = "par" , subType = "CITY"     -> Paris
     *   keyword = "tokyo", subType = "AIRPORT" -> NRT/HND
     *
     * Notes:
     *  - subType can be CITY, AIRPORT, or a comma list "CITY,AIRPORT"
     *  - page[limit] defaults to 10 here; tune as needed
     */
    @GET("v1/reference-data/locations")
    suspend fun searchCities(
        @Header("Authorization") bearerToken: String,
        @Query("keyword") keyword: String,
        @Query("subType") subType: String = "CITY",
        @Query("page[limit]") limit: Int = 10
    ): CityResponse
}

