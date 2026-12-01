package com.example.api_implementacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CachedMatchEnrichmentDao {
    @Query("SELECT * FROM cached_match_enrichment")
    abstract fun observeAll(): Flow<List<CachedMatchEnrichmentEntity>>

    @Query("SELECT * FROM cached_match_enrichment WHERE matchId = :id")
    abstract fun observeById(id: Int): Flow<CachedMatchEnrichmentEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(list: List<CachedMatchEnrichmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(entity: CachedMatchEnrichmentEntity)

    @Query("DELETE FROM cached_match_enrichment WHERE cachedAt < :timestamp")
    abstract suspend fun deleteOlderThan(timestamp: Long)

    @Query("DELETE FROM cached_match_enrichment")
    abstract suspend fun clear()

    @Transaction
    open suspend fun upsertAll(list: List<CachedMatchEnrichmentEntity>) {
        insertAll(list)
    }
}
