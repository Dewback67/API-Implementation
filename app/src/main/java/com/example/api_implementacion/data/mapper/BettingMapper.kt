package com.example.api_implementacion.data.mapper

import com.example.api_implementacion.data.remote.dto.FixtureDto
import com.example.api_implementacion.data.remote.dto.MarginDto
import com.example.api_implementacion.data.remote.dto.PredictionDto
import com.example.api_implementacion.model.MarginModel
import com.example.api_implementacion.model.MatchModel

object BettingMapper {
    fun mapPredictionToMatch(prediction: PredictionDto, fixture: FixtureDto? = null): MatchModel {
        return MatchModel(
            id = prediction.id.toString(),
            league = prediction.league,
            homeTeam = prediction.home,
            awayTeam = prediction.away,
            kickoffUtc = prediction.kickoffUtc,
            fairOddsHome = prediction.fairOdds.home,
            fairOddsDraw = prediction.fairOdds.draw,
            fairOddsAway = prediction.fairOdds.away,
            fairProbHome = prediction.fairProbabilities.home,
            fairProbDraw = prediction.fairProbabilities.draw,
            fairProbAway = prediction.fairProbabilities.away,
            fairSource = prediction.fairSource,
            status = prediction.status,
            valueEdge = prediction.value?.edge,
            valueBookmaker = prediction.value?.bookmaker,
            homeScore = fixture?.score?.home,
            awayScore = fixture?.score?.away,
            liveStatus = fixture?.status
        )
    }

    fun mapMargin(dto: MarginDto): MarginModel {
        return MarginModel(
            bookmaker = dto.bookmaker,
            margin = dto.margin
        )
    }
}
