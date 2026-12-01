package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CachedPredictionDao {
    @Query("SELECT * FROM cached_predictions ORDER BY kickoffUtcMillis ASC")
    abstract fun observeAll(): Flow<List<CachedPredictionEntity>>

    @Query("SELECT MAX(cachedAt) FROM cached_predictions")
    abstract fun observeLastUpdate(): Flow<Long?>

    @Query("SELECT MAX(cachedAt) FROM cached_predictions")
    abstract suspend fun getLastUpdate(): Long?

    @Query("SELECT COUNT(*) FROM cached_predictions")
    abstract suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(list: List<CachedPredictionEntity>)

    @Query("DELETE FROM cached_predictions")
    abstract suspend fun clear()

    @Transaction
    open suspend fun replaceAll(list: List<CachedPredictionEntity>) {
        clear()
        insertAll(list)
    }
}
