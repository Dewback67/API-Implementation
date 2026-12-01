package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMarginDao {
    @Query("SELECT * FROM cached_margins")
    fun observeMargins(): Flow<List<CachedMarginEntity>>

    @Query("SELECT MAX(cachedAt) FROM cached_margins")
    suspend fun getLastMarginUpdateTimestamp(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<CachedMarginEntity>)

    @Query("DELETE FROM cached_margins")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(list: List<CachedMarginEntity>) {
        deleteAll()
        insertAll(list)
    }
}
