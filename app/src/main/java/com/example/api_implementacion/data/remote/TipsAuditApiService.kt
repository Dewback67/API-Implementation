package com.example.api_implementacion.data.remote

import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET

interface TipsAuditApiService {
    @GET("predictions")
    suspend fun getPredictionsElement(): JsonElement

    @GET("margins")
    suspend fun getMarginsElement(): JsonElement
}
