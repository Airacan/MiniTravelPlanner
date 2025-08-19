package com.example.minitravelplanner.repository

// data/repository/CityRepository.kt

import com.example.minitravelplanner.APIs.AmadeusAuthApi
import com.example.minitravelplanner.APIs.AmadeusCityApi
import com.example.minitravelplanner.APIs.CityData

class AmadeusCityRepository(
    private val authApi: AmadeusAuthApi,
    private val cityApi: AmadeusCityApi,
    private val clientId: String,
    private val clientSecret: String
) {
    private var token: String? = null
    private var tokenExpiryTime: Long = 0L // epoch millis (optional; see note below)

    private suspend fun ensureToken(): String {
        val now = System.currentTimeMillis()
        if (token != null && now < tokenExpiryTime) {
            return token!!
        }
        val auth = authApi.getToken(clientId = clientId, clientSecret = clientSecret)
        token = "Bearer ${auth.access_token}"
        // If you want actual expiry handling, set:
        // tokenExpiryTime = now + (auth.expires_in - 30) * 1000L
        return token!!
    }

    /** Search only cities (recommended for your home list). */
    suspend fun searchCities(keyword: String, limit: Int = 20): List<CityData> {
        val bearer = ensureToken()
        return cityApi.searchCities(
            bearerToken = bearer,
            keyword = keyword,
            subType = "CITY",
            limit = limit
        ).data
    }

    /** Optional: search only airports (if you need airport picking). */
    suspend fun searchAirports(keyword: String, limit: Int = 20): List<CityData> {
        val bearer = ensureToken()
        return cityApi.searchCities(
            bearerToken = bearer,
            keyword = keyword,
            subType = "AIRPORT",
            limit = limit
        ).data
    }

    /** Optional: search both cities and airports in one shot. */
    suspend fun searchLocations(keyword: String, limit: Int = 20): List<CityData> {
        val bearer = ensureToken()
        return cityApi.searchCities(
            bearerToken = bearer,
            keyword = keyword,
            subType = "CITY,AIRPORT",
            limit = limit
        ).data
    }
}
