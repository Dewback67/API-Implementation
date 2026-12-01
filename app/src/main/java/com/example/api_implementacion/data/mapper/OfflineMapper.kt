package com.example.api_implementacion.data.mapper

import com.example.api_implementacion.data.local.CachedMatchEnrichmentEntity
import com.example.api_implementacion.data.local.CachedPredictionEntity
import com.example.api_implementacion.data.remote.dto.PredictionDto
import com.example.api_implementacion.model.MatchModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfflineMapper {
    fun PredictionDto.toCachedEntity(cachedAt: Long): CachedPredictionEntity {
        val millis = try {
            val cleanDate = if (kickoffUtc.length >= 19) kickoffUtc.substring(0, 19) else kickoffUtc
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(cleanDate)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

        return CachedPredictionEntity(
            matchId = id,
            league = league,
            home = home,
            away = away,
            kickoffUtcMillis = millis,
            fairOddsHome = fairOdds.home,
            fairOddsDraw = fairOdds.draw,
            fairOddsAway = fairOdds.away,
            fairProbHome = fairProbabilities.home,
            fairProbDraw = fairProbabilities.draw,
            fairProbAway = fairProbabilities.away,
            fairSource = fairSource,
            status = status,
            valueEdge = value?.edge,
            valueBookmaker = value?.bookmaker,
            cachedAt = cachedAt
        )
    }

    fun CachedPredictionEntity.toDomain(enrichment: CachedMatchEnrichmentEntity?): MatchModel {
        val formattedKickoff = try {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(kickoffUtcMillis))
        } catch (e: Exception) {
            ""
        }

        return MatchModel(
            id = matchId.toString(),
            league = league,
            homeTeam = home,
            awayTeam = away,
            kickoffUtc = formattedKickoff,
            fairOddsHome = fairOddsHome,
            fairOddsDraw = fairOddsDraw,
            fairOddsAway = fairOddsAway,
            fairProbHome = fairProbHome,
            fairProbDraw = fairProbDraw,
            fairProbAway = fairProbAway,
            fairSource = fairSource,
            status = status,
            valueEdge = valueEdge,
            valueBookmaker = valueBookmaker,
            homeScore = enrichment?.homeScore,
            awayScore = enrichment?.awayScore,
            liveStatus = enrichment?.liveStatus
        )
    }
}
