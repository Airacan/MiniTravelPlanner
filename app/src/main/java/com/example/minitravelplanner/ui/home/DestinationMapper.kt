package com.example.minitravelplanner.ui.home

// ui/home/DestinationMapper.kt
import com.example.minitravelplanner.APIs.CityData
import java.util.Locale

object DestinationMapper {
    fun toUi(cities: List<CityData>): List<DestinationUi> =
        cities
            .filter { it.iataCode?.length == 3 } // keep only those we can price
            .map { c ->
                DestinationUi(
                    id = c.iataCode!!.uppercase(),   // <- destIata for pricing
                    name = c.name,
                    country = c.address?.countryCode?.uppercase().orEmpty(),
                    priceText = null
                )
            }
}
