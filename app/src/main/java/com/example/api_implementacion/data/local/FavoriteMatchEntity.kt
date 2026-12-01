package com.example.api_implementacion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_matches")
data class FavoriteMatchEntity(
    @PrimaryKey
    val matchId: Int,
    val league: String,
    val home: String,
    val away: String,
    val kickoffUtcMillis: Long,
    val oddsHomeAtSave: Double,
    val oddsDrawAtSave: Double,
    val oddsAwayAtSave: Double,
    val probHomeAtSave: Double,
    val probDrawAtSave: Double,
    val probAwayAtSave: Double,
    val addedAt: Long = System.currentTimeMillis()
)
