package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMatchEnrichmentDao {
    @Query("SELECT * FROM cached_enrichments")
    fun observeEnrichments(): Flow<List<CachedMatchEnrichmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<CachedMatchEnrichmentEntity>)

    @Query("DELETE FROM cached_enrichments")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(list: List<CachedMatchEnrichmentEntity>) {
        deleteAll()
        insertAll(list)
    }
}
