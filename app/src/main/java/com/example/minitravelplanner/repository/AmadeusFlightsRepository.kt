package com.example.minitravelplanner.repository

import com.example.minitravelplanner.APIs.AmadeusAuthApi
import com.example.minitravelplanner.APIs.AmadeusFlightsApi
import java.math.BigDecimal
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.TimeSource

class AmadeusFlightsRepository(
    private val authApi: AmadeusAuthApi,
    private val flightsApi: AmadeusFlightsApi,
    private val clientId: String,
    private val clientSecret: String,
    private val defaultCurrency: String = "CAD"
) {
    private var token: String? = null
    private var tokenExpiryTime: Long = 0L // epoch millis

    private suspend fun ensureToken(): String {
        val now = System.currentTimeMillis()
        if (token != null && now < tokenExpiryTime) {
            return token!!
        }

        val auth = authApi.getToken(clientId = clientId, clientSecret = clientSecret)
        // buffer 30s to avoid edge expiry
        token = "Bearer ${auth.access_token}"
        return token!!
    }

    /**
     * Returns the CHEAPEST total price (as BigDecimal + currency) for the given route/date(s),
     * or null if no offers returned.
     *
     * @param originIata e.g., "YYZ"
     * @param destIata e.g., "CDG"
     * @param depart "YYYY-MM-DD"
     * @param returnDate null for one-way, or "YYYY-MM-DD" for round-trip
     * @param adults >= 1
     */
    suspend fun getCheapestPrice(
        originIata: String,
        destIata: String,
        depart: String,
        returnDate: String? = null,
        adults: Int = 1,
        currency: String = defaultCurrency,
        nonStop: Boolean? = null
    ): PriceQuote? {
        val bt = ensureToken()
        val resp = flightsApi.searchFlightOffers(
            bearerToken = bt,
            originIata = originIata,
            destIata = destIata,
            departureDate = depart,
            returnDate = returnDate,
            adults = adults,
            currency = currency,
            nonStop = nonStop,
            max = 20
        )

        val cheapest = resp.data
            .mapNotNull { offer ->
                val ccy = offer.price?.currency ?: currency
                val amount = offer.price?.total?.toBigDecimalOrNull()
                amount?.let { PriceQuote(amount = it, currency = ccy) }
            }
            .minByOrNull { it.amount }

        return cheapest
    }
}

data class PriceQuote(val amount: BigDecimal, val currency: String) {
    override fun toString(): String = "$currency ${amount.setScale(0, java.math.RoundingMode.HALF_UP)}"
}
