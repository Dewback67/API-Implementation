package com.example.api_implementacion.model

data class FavoriteMatch(
    val id: Int,
    val league: String,
    val homeTeam: String,
    val awayTeam: String,
    val kickoffUtc: String,
    val oddsHomeAtSave: Double,
    val oddsDrawAtSave: Double,
    val oddsAwayAtSave: Double,
    val probHomeAtSave: Double,
    val probDrawAtSave: Double,
    val probAwayAtSave: Double,
    val addedAt: Long
)
