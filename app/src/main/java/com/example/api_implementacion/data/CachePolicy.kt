package com.example.api_implementacion.data

object CachePolicy {
    const val PREDICTIONS_TTL_MS = 15 * 60 * 1000L // 15 minutes
    const val MARGINS_TTL_MS = 6 * 60 * 60 * 1000L // 6 hours
    const val ENRICHMENT_TTL_MS = 2 * 60 * 1000L // 2 minutes
}
