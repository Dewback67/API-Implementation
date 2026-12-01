package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedPredictionDao {
    @Query("SELECT * FROM cached_predictions")
    fun observePredictions(): Flow<List<CachedPredictionEntity>>

    @Query("SELECT MAX(cachedAt) FROM cached_predictions")
    fun observeLastUpdate(): Flow<Long?>

    @Query("SELECT MAX(cachedAt) FROM cached_predictions")
    suspend fun getLastUpdateTimestamp(): Long?

    @Query("SELECT COUNT(*) FROM cached_predictions")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<CachedPredictionEntity>)

    @Query("DELETE FROM cached_predictions")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(list: List<CachedPredictionEntity>) {
        deleteAll()
        insertAll(list)
    }
}
