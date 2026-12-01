package com.example.api_implementacion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_enrichments")
data class CachedMatchEnrichmentEntity(
    @PrimaryKey
    val matchId: Int,
    val homeScore: Int?,
    val awayScore: Int?,
    val liveStatus: String?,
    val cachedAt: Long
)
