package com.example.api_implementacion.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FavoriteMatchEntity::class], version = 1, exportSchema = false)
abstract class BettingDatabase : RoomDatabase() {
    abstract fun favoriteMatchDao(): FavoriteMatchDao
}
