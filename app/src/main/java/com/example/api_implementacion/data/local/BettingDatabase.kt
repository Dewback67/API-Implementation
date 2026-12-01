package com.example.api_implementacion.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_predictions` (
                `matchId` INTEGER NOT NULL PRIMARY KEY,
                `league` TEXT NOT NULL,
                `home` TEXT NOT NULL,
                `away` TEXT NOT NULL,
                `kickoffUtcMillis` INTEGER NOT NULL,
                `fairOddsHome` REAL NOT NULL,
                `fairOddsDraw` REAL NOT NULL,
                `fairOddsAway` REAL NOT NULL,
                `fairProbHome` REAL NOT NULL,
                `fairProbDraw` REAL NOT NULL,
                `fairProbAway` REAL NOT NULL,
                `fairSource` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `valueEdge` REAL,
                `valueBookmaker` TEXT,
                `cachedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_margins` (
                `bookmaker` TEXT NOT NULL PRIMARY KEY,
                `margin` REAL NOT NULL,
                `cachedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_match_enrichment` (
                `matchId` INTEGER NOT NULL PRIMARY KEY,
                `homeScore` INTEGER,
                `awayScore` INTEGER,
                `liveStatus` TEXT,
                `cachedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        FavoriteMatchEntity::class,
        CachedPredictionEntity::class,
        CachedMarginEntity::class,
        CachedMatchEnrichmentEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BettingDatabase : RoomDatabase() {
    abstract fun favoriteMatchDao(): FavoriteMatchDao
    abstract fun cachedPredictionDao(): CachedPredictionDao
    abstract fun cachedMarginDao(): CachedMarginDao
    abstract fun cachedMatchEnrichmentDao(): CachedMatchEnrichmentDao
}
