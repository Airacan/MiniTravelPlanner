package com.example.minitravelplanner.APIs

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AmadeusRetrofit {
    private const val BASE_URL = "https://test.api.amadeus.com/"

    private fun retrofit(): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    fun auth(): AmadeusAuthApi =
        retrofit().create(AmadeusAuthApi::class.java)

    fun flights(): AmadeusFlightsApi =
        retrofit().create(AmadeusFlightsApi::class.java)

    fun city(): AmadeusCityApi =
        retrofit().create(AmadeusCityApi::class.java)
}
