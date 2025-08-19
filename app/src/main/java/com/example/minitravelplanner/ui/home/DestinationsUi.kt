// ui/home/DestinationUi.kt
package com.example.minitravelplanner.ui.home


data class DestinationUi(
    val id: String,             // city/airport IATA (e.g., "PAR")
    val name: String,
    val country: String,
    val priceText: String? = null,
    val isSaved: Boolean = false
)
