package com.example.api_implementacion.data.mapper

import com.example.api_implementacion.data.local.FavoriteMatchEntity
import com.example.api_implementacion.model.FavoriteMatch
import com.example.api_implementacion.model.MatchModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FavoriteMapper {
    fun FavoriteMatchEntity.toDomain(): FavoriteMatch {
        return FavoriteMatch(
            id = matchId,
            league = league,
            homeTeam = home,
            awayTeam = away,
            kickoffUtc = try {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date(kickoffUtcMillis))
            } catch (e: Exception) {
                ""
            },
            oddsHomeAtSave = oddsHomeAtSave,
            oddsDrawAtSave = oddsDrawAtSave,
            oddsAwayAtSave = oddsAwayAtSave,
            probHomeAtSave = probHomeAtSave,
            probDrawAtSave = probDrawAtSave,
            probAwayAtSave = probAwayAtSave,
            addedAt = addedAt
        )
    }

    fun MatchModel.toFavoriteEntity(): FavoriteMatchEntity {
        val millis = try {
            val cleanDate = if (kickoffUtc.length >= 19) kickoffUtc.substring(0, 19) else kickoffUtc
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(cleanDate)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

        return FavoriteMatchEntity(
            matchId = id.toIntOrNull() ?: 0,
            league = league,
            home = homeTeam,
            away = awayTeam,
            kickoffUtcMillis = millis,
            oddsHomeAtSave = fairOddsHome,
            oddsDrawAtSave = fairOddsDraw,
            oddsAwayAtSave = fairOddsAway,
            probHomeAtSave = fairProbHome,
            probDrawAtSave = fairProbDraw,
            probAwayAtSave = fairProbAway
        )
    }
}
