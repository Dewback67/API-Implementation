package com.example.api_implementacion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_predictions")
data class CachedPredictionEntity(
    @PrimaryKey
    val matchId: Int,
    val league: String,
    val home: String,
    val away: String,
    val kickoffUtcMillis: Long,
    val fairOddsHome: Double,
    val fairOddsDraw: Double,
    val fairOddsAway: Double,
    val fairProbHome: Double,
    val fairProbDraw: Double,
    val fairProbAway: Double,
    val fairSource: String,
    val status: String,
    val valueEdge: Double?,
    val valueBookmaker: String?,
    val cachedAt: Long
)
