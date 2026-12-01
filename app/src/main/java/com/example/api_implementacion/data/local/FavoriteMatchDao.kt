package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMatchDao {
    @Query("SELECT * FROM favorite_matches ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteMatchEntity>>

    @Query("SELECT matchId FROM favorite_matches")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteMatchEntity)

    @Query("DELETE FROM favorite_matches WHERE matchId = :id")
    suspend fun deleteById(id: Int)
}
