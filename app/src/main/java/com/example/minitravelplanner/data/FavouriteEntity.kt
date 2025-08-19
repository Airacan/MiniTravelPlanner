package com.example.minitravelplanner.data

// data/favorites/FavoriteEntity.kt
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,     // IATA
    val name: String,
    val country: String,
    val priceText: String?
)
