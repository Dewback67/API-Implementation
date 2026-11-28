package com.example.api_implementacion.data.remote

import com.example.api_implementacion.data.remote.dto.FixtureDto
import com.example.api_implementacion.data.remote.dto.LeagueDto
import com.example.api_implementacion.data.remote.dto.SportApiResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface SportApiService {
    @GET("fixtures/date/{date}")
    suspend fun getFixturesByDate(@Path("date") date: String): SportApiResponse<List<FixtureDto>>

    @GET("fixtures/{id}")
    suspend fun getFixtureDetail(@Path("id") id: String): SportApiResponse<FixtureDto>

    @GET("leagues")
    suspend fun getLeagues(): SportApiResponse<List<LeagueDto>>
}
