package com.example.api_implementacion.di

import android.content.Context
import com.example.api_implementacion.data.local.CachedMarginDao
import com.example.api_implementacion.data.local.CachedMatchEnrichmentDao
import com.example.api_implementacion.data.local.CachedPredictionDao
import com.example.api_implementacion.data.local.FavoriteMatchDao
import com.example.api_implementacion.data.remote.SportApiService
import com.example.api_implementacion.data.remote.TipsAuditApiService
import com.example.api_implementacion.data.repository.BettingRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DatabaseEntryPoint {
    val favoriteMatchDao: FavoriteMatchDao
    val cachedPredictionDao: CachedPredictionDao
    val cachedMarginDao: CachedMarginDao
    val cachedMatchEnrichmentDao: CachedMatchEnrichmentDao
}

interface AppContainer {
    val bettingRepository: BettingRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val databaseEntryPoint = EntryPointAccessors.fromApplication(
        context,
        DatabaseEntryPoint::class.java
    )

    private val favoriteMatchDao = databaseEntryPoint.favoriteMatchDao
    private val cachedPredictionDao = databaseEntryPoint.cachedPredictionDao
    private val cachedMarginDao = databaseEntryPoint.cachedMarginDao
    private val cachedMatchEnrichmentDao = databaseEntryPoint.cachedMatchEnrichmentDao

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val sportApiInterceptor = Interceptor { chain ->
        val original = chain.request()
        val request = original.newBuilder()
            .header("X-Api-Key", "TU_API_KEY")
            .method(original.method, original.body)
            .build()
        chain.proceed(request)
    }

    private val tipsAuditOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val sportApiOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(sportApiInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val jsonMediaType = "application/json; charset=UTF8".toMediaType()

    private val tipsAuditRetrofit = Retrofit.Builder()
        .baseUrl("https://tipsaudit.com/api/v1/")
        .client(tipsAuditOkHttpClient)
        .addConverterFactory(json.asConverterFactory(jsonMediaType))
        .build()

    private val sportApiRetrofit = Retrofit.Builder()
        .baseUrl("https://sportapi.ai/api/")
        .client(sportApiOkHttpClient)
        .addConverterFactory(json.asConverterFactory(jsonMediaType))
        .build()

    private val tipsAuditApiService: TipsAuditApiService by lazy {
        tipsAuditRetrofit.create(TipsAuditApiService::class.java)
    }

    private val sportApiService: SportApiService by lazy {
        sportApiRetrofit.create(SportApiService::class.java)
    }

    override val bettingRepository: BettingRepository by lazy {
        BettingRepository(
            tipsAuditApiService,
            sportApiService,
            favoriteMatchDao,
            cachedPredictionDao,
            cachedMarginDao,
            cachedMatchEnrichmentDao
        )
    }
}
