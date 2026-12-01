package com.example.api_implementacion.data.repository

import android.util.Log
import com.example.api_implementacion.data.CachePolicy
import com.example.api_implementacion.data.local.CachedMarginDao
import com.example.api_implementacion.data.local.CachedMarginEntity
import com.example.api_implementacion.data.local.CachedMatchEnrichmentDao
import com.example.api_implementacion.data.local.CachedMatchEnrichmentEntity
import com.example.api_implementacion.data.local.CachedPredictionDao
import com.example.api_implementacion.data.local.FavoriteMatchDao
import com.example.api_implementacion.data.mapper.BettingMapper
import com.example.api_implementacion.data.mapper.FavoriteMapper.toDomain
import com.example.api_implementacion.data.mapper.FavoriteMapper.toFavoriteEntity
import com.example.api_implementacion.data.mapper.OfflineMapper.toCachedEntity
import com.example.api_implementacion.data.mapper.OfflineMapper.toDomain
import com.example.api_implementacion.data.remote.SportApiService
import com.example.api_implementacion.data.remote.TipsAuditApiService
import com.example.api_implementacion.data.remote.dto.MarginsResponseDto
import com.example.api_implementacion.data.remote.dto.PredictionDto
import com.example.api_implementacion.model.FavoriteMatch
import com.example.api_implementacion.model.MarginModel
import com.example.api_implementacion.model.MatchModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BettingRepository @Inject constructor(
    private val tipsAuditApiService: TipsAuditApiService,
    private val sportApiService: SportApiService,
    private val favoriteMatchDao: FavoriteMatchDao,
    private val cachedPredictionDao: CachedPredictionDao,
    private val cachedMarginDao: CachedMarginDao,
    private val cachedMatchEnrichmentDao: CachedMatchEnrichmentDao
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    // --- Legacy / Direct API functions (kept intact) ---
    suspend fun getPredictions(date: String? = null): Result<List<MatchModel>> {
        return withContext(Dispatchers.IO) {
            try {
                val element = tipsAuditApiService.getPredictionsElement()
                val predictionDtos: List<PredictionDto> = parsePredictions(element)
                
                val currentDate = date ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val fixturesMap = try {
                    val response = sportApiService.getFixturesByDate(currentDate)
                    if (response.success && response.data != null) {
                        response.data.associateBy { "${it.homeTeam}_${it.awayTeam}".lowercase() }
                    } else {
                        emptyMap()
                    }
                } catch (e: Exception) {
                    emptyMap()
                }

                val matches = predictionDtos.map { pred ->
                    val key = "${pred.home}_${pred.away}".lowercase()
                    val fixture = fixturesMap[key]
                    BettingMapper.mapPredictionToMatch(pred, fixture)
                }
                Result.success(matches)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getMargins(): Result<List<MarginModel>> {
        return withContext(Dispatchers.IO) {
            try {
                val element = tipsAuditApiService.getMarginsElement()
                val response = json.decodeFromJsonElement<MarginsResponseDto>(element)
                val margins = response.bookmakers.map {
                    MarginModel(
                        bookmaker = it.name,
                        margin = it.avgMargin * 100
                    )
                }
                Result.success(margins)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getMatchDetail(id: String): Result<MatchModel?> {
        return withContext(Dispatchers.IO) {
            try {
                val element = tipsAuditApiService.getPredictionsElement()
                val predictionDtos = parsePredictions(element)
                val prediction = predictionDtos.find { id.toIntOrNull() == it.id }
                if (prediction != null) {
                    var fixture: com.example.api_implementacion.data.remote.dto.FixtureDto? = null
                    try {
                        val detailResp = sportApiService.getFixtureDetail(id)
                        if (detailResp.success) {
                            fixture = detailResp.data
                        }
                    } catch (e: Exception) {
                    }
                    Result.success(BettingMapper.mapPredictionToMatch(prediction, fixture))
                } else {
                    Result.success(null)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // --- Offline-first functions ---

    fun observeMatches(): Flow<List<MatchModel>> {
        return combine(
            cachedPredictionDao.observePredictions(),
            cachedMatchEnrichmentDao.observeEnrichments()
        ) { predictions, enrichments ->
            val enrichMap = enrichments.associateBy { it.matchId }
            predictions.map { pred ->
                pred.toDomain(enrichMap[pred.matchId])
            }
        }
    }

    fun observeLastUpdate(): Flow<Long?> {
        return cachedPredictionDao.observeLastUpdate()
    }

    suspend fun hasCachedMatches(): Boolean {
        return withContext(Dispatchers.IO) {
            cachedPredictionDao.getCount() > 0
        }
    }

    suspend fun refreshMatches(force: Boolean = false): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val lastUpdate = cachedPredictionDao.getLastUpdateTimestamp() ?: 0L
                val count = cachedPredictionDao.getCount()

                if (!force && count > 0 && (now - lastUpdate < CachePolicy.PREDICTIONS_TTL_MS)) {
                    return@withContext Result.success(Unit)
                }

                val element = tipsAuditApiService.getPredictionsElement()
                val predictionDtos = parsePredictions(element)
                val entities = predictionDtos.map { it.toCachedEntity(now) }
                cachedPredictionDao.replaceAll(entities)

                // Best-effort SportAPI enrichment
                try {
                    val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    val response = sportApiService.getFixturesByDate(currentDate)
                    if (response.success && response.data != null) {
                        val predMap = predictionDtos.associate { "${it.home}_${it.away}".lowercase() to it.id }
                        val enrichments = response.data.mapNotNull { fixture ->
                            val key = "${fixture.homeTeam}_${fixture.awayTeam}".lowercase()
                            val matchId = predMap[key]
                            if (matchId != null) {
                                CachedMatchEnrichmentEntity(
                                    matchId = matchId,
                                    homeScore = fixture.score?.home,
                                    awayScore = fixture.score?.away,
                                    liveStatus = fixture.status,
                                    cachedAt = now
                                )
                            } else null
                        }
                        if (enrichments.isNotEmpty()) {
                            cachedMatchEnrichmentDao.replaceAll(enrichments)
                        }
                    }
                } catch (e: Exception) {
                    Log.w("BettingRepository", "SportAPI enrichment update failed: ${e.message}")
                }

                Result.success(Unit)
            } catch (e: java.io.IOException) {
                Result.failure(Exception("Error de red: Comprueba tu conexión a internet."))
            } catch (e: retrofit2.HttpException) {
                Result.failure(Exception("Error del servidor (${e.code()}). Inténtalo más tarde."))
            } catch (e: Exception) {
                Result.failure(Exception(e.localizedMessage ?: "Error desconocido al actualizar partidos."))
            }
        }
    }

    fun observeMargins(): Flow<List<MarginModel>> {
        return cachedMarginDao.observeMargins().map { entities ->
            entities.map { MarginModel(bookmaker = it.bookmaker, margin = it.margin) }
        }
    }

    suspend fun refreshMargins(force: Boolean = false): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val lastUpdate = cachedMarginDao.getLastMarginUpdateTimestamp() ?: 0L
                if (!force && (now - lastUpdate < CachePolicy.MARGINS_TTL_MS)) {
                    return@withContext Result.success(Unit)
                }

                val element = tipsAuditApiService.getMarginsElement()
                val response = json.decodeFromJsonElement<MarginsResponseDto>(element)
                val entities = response.bookmakers.map {
                    CachedMarginEntity(
                        bookmaker = it.name,
                        margin = it.avgMargin * 100,
                        cachedAt = now
                    )
                }
                cachedMarginDao.replaceAll(entities)
                Result.success(Unit)
            } catch (e: java.io.IOException) {
                Result.failure(Exception("Error de red: Comprueba tu conexión a internet."))
            } catch (e: retrofit2.HttpException) {
                Result.failure(Exception("Error del servidor (${e.code()}). Inténtalo más tarde."))
            } catch (e: Exception) {
                Result.failure(Exception(e.localizedMessage ?: "Error desconocido al actualizar márgenes."))
            }
        }
    }

    // --- Favorites operations ---

    fun observeFavorites(): Flow<List<FavoriteMatch>> {
        return favoriteMatchDao.observeFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun observeFavoriteIds(): Flow<Set<Int>> {
        return favoriteMatchDao.observeFavoriteIds().map { ids ->
            ids.toSet()
        }
    }

    suspend fun addFavorite(match: MatchModel) {
        withContext(Dispatchers.IO) {
            favoriteMatchDao.insert(match.toFavoriteEntity())
        }
    }

    suspend fun removeFavorite(matchId: Int) {
        withContext(Dispatchers.IO) {
            favoriteMatchDao.deleteById(matchId)
        }
    }

    private fun parsePredictions(element: JsonElement): List<PredictionDto> {
        return when (element) {
            is JsonArray -> json.decodeFromJsonElement(element)
            is JsonObject -> {
                val arr = element["predictions"] ?: element["matches"] ?: element["data"] ?: element["items"] ?: element.values.firstOrNull { it is JsonArray }
                if (arr is JsonArray) {
                    json.decodeFromJsonElement(arr)
                } else {
                    element.values.mapNotNull {
                        try { json.decodeFromJsonElement<PredictionDto>(it) } catch (e: Exception) { null }
                    }
                }
            }
            else -> emptyList()
        }
    }
}
