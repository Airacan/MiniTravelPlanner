package com.example.minitravelplanner.data

// data/favorites/FavoritesDb.kt

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = false)
abstract class FavoritesDb : RoomDatabase() {
    abstract fun dao(): FavoriteDao

    companion object {
        @Volatile private var INSTANCE: FavoritesDb? = null
        fun get(context: Context): FavoritesDb =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FavoritesDb::class.java,
                    "favorites.db"
                ).build().also { INSTANCE = it }
            }
    }
}
