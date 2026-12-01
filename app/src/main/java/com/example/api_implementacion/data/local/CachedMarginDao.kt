package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CachedMarginDao {
    @Query("SELECT * FROM cached_margins")
    abstract fun observeAll(): Flow<List<CachedMarginEntity>>

    @Query("SELECT MAX(cachedAt) FROM cached_margins")
    abstract fun observeLastUpdate(): Flow<Long?>

    @Query("SELECT MAX(cachedAt) FROM cached_margins")
    abstract suspend fun getLastUpdate(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(list: List<CachedMarginEntity>)

    @Query("DELETE FROM cached_margins")
    abstract suspend fun clear()

    @Transaction
    open suspend fun replaceAll(list: List<CachedMarginEntity>) {
        clear()
        insertAll(list)
    }
}
