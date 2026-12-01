package com.example.api_implementacion.di

import android.content.Context
import androidx.room.Room
import com.example.api_implementacion.data.local.BettingDatabase
import com.example.api_implementacion.data.local.CachedMarginDao
import com.example.api_implementacion.data.local.CachedMatchEnrichmentDao
import com.example.api_implementacion.data.local.CachedPredictionDao
import com.example.api_implementacion.data.local.FavoriteMatchDao
import com.example.api_implementacion.data.local.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideBettingDatabase(@ApplicationContext context: Context): BettingDatabase {
        return Room.databaseBuilder(
            context,
            BettingDatabase::class.java,
            "betting_info.db"
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideFavoriteMatchDao(database: BettingDatabase): FavoriteMatchDao {
        return database.favoriteMatchDao()
    }

    @Provides
    @Singleton
    fun provideCachedPredictionDao(database: BettingDatabase): CachedPredictionDao {
        return database.cachedPredictionDao()
    }

    @Provides
    @Singleton
    fun provideCachedMarginDao(database: BettingDatabase): CachedMarginDao {
        return database.cachedMarginDao()
    }

    @Provides
    @Singleton
    fun provideCachedMatchEnrichmentDao(database: BettingDatabase): CachedMatchEnrichmentDao {
        return database.cachedMatchEnrichmentDao()
    }
}
