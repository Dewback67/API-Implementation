package com.example.api_implementacion.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SportApiResponse<T>(
    val success: Boolean = true,
    val data: T? = null,
    val message: String? = null
)

@Serializable
data class FixtureDto(
    val id: String,
    @SerialName("league_id") val leagueId: String? = null,
    @SerialName("home_team") val homeTeam: String? = null,
    @SerialName("away_team") val awayTeam: String? = null,
    val status: String? = null,
    val score: ScoreDto? = null,
    @SerialName("match_time") val matchTime: String? = null
)

@Serializable
data class ScoreDto(
    val home: Int? = null,
    val away: Int? = null
)

@Serializable
data class LeagueDto(
    val id: String,
    val name: String
)
