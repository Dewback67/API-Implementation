package com.example.api_implementacion.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookmakerMarginDto(
    val name: String,
    @SerialName("avg_margin") val avgMargin: Double
)

@Serializable
data class MarginsResponseDto(
    val source: String? = null,
    val bookmakers: List<BookmakerMarginDto> = emptyList()
)

@Serializable
data class PredictionDto(
    val id: Int,
    val league: String,
    val home: String,
    val away: String,
    @SerialName("kickoff_utc") val kickoffUtc: String,
    @SerialName("fair_odds") val fairOdds: FairOddsDto,
    @SerialName("fair_probabilities") val fairProbabilities: FairProbabilitiesDto,
    @SerialName("fair_source") val fairSource: String,
    val status: String,
    val value: ValueDto? = null
)

@Serializable
data class FairOddsDto(
    val home: Double,
    val draw: Double,
    val away: Double
)

@Serializable
data class FairProbabilitiesDto(
    val home: Double,
    val draw: Double,
    val away: Double
)

@Serializable
data class ValueDto(
    val selection: String? = null,
    @SerialName("best_soft_odds") val bestSoftOdds: Double? = null,
    val bookmaker: String? = null,
    @SerialName("fair_odds") val fairOdds: Double? = null,
    @SerialName("price_gap") val priceGap: Double? = null,
    val edge: Double? = null
)

@Serializable
data class MarginDto(
    val bookmaker: String,
    val margin: Double
)
