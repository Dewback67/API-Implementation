package com.example.api_implementacion.model

data class MatchModel(
    val id: String,
    val league: String,
    val homeTeam: String,
    val awayTeam: String,
    val kickoffUtc: String,
    val fairOddsHome: Double,
    val fairOddsDraw: Double,
    val fairOddsAway: Double,
    val fairProbHome: Double,
    val fairProbDraw: Double,
    val fairProbAway: Double,
    val fairSource: String,
    val status: String,
    val valueEdge: Double? = null,
    val valueBookmaker: String? = null,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val liveStatus: String? = null
)
