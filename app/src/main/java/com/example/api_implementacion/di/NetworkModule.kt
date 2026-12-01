package com.example.api_implementacion.di

import com.example.api_implementacion.data.remote.SportApiService
import com.example.api_implementacion.data.remote.TipsAuditApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Provides
    @Singleton
    fun provideTipsAuditApiService(json: Json): TipsAuditApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder().addInterceptor(loggingInterceptor).build()
        val mediaType = "application/json; charset=UTF8".toMediaType()
        return Retrofit.Builder()
            .baseUrl("https://tipsaudit.com/api/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory(mediaType))
            .build()
            .create(TipsAuditApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSportApiService(json: Json): SportApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val sportApiInterceptor = Interceptor { chain ->
            val original = chain.request()
            val request = original.newBuilder()
                .header("X-Api-Key", "TU_API_KEY")
                .method(original.method, original.body)
                .build()
            chain.proceed(request)
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(sportApiInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
        val mediaType = "application/json; charset=UTF8".toMediaType()
        return Retrofit.Builder()
            .baseUrl("https://sportapi.ai/api/")
            .client(client)
            .addConverterFactory(json.asConverterFactory(mediaType))
            .build()
            .create(SportApiService::class.java)
    }
}
