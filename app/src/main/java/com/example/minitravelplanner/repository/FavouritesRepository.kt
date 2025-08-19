package com.example.minitravelplanner.repository

// repository/FavoritesRepository.kt

import com.example.minitravelplanner.data.FavoriteDao
import com.example.minitravelplanner.data.FavoriteEntity
import com.example.minitravelplanner.ui.home.DestinationUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository(private val dao: FavoriteDao) {

    val favoritesFlow: Flow<List<DestinationUi>> =
        dao.getAll().map { list ->
            list.map { e ->
                DestinationUi(
                    id = e.id,
                    name = e.name,
                    country = e.country,
                    priceText = e.priceText,
                    isSaved = true
                )
            }
        }

    suspend fun isFavorite(id: String): Boolean = dao.isFavorite(id)

    suspend fun add(dest: DestinationUi) {
        dao.upsert(FavoriteEntity(dest.id, dest.name, dest.country, dest.priceText))
    }

    suspend fun remove(id: String) {
        dao.deleteById(id)
    }
}
