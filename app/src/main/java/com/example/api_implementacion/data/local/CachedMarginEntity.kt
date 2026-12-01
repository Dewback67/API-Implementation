package com.example.api_implementacion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_margins")
data class CachedMarginEntity(
    @PrimaryKey
    val bookmaker: String,
    val margin: Double,
    val cachedAt: Long
)
