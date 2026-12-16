package com.additionalany.app.data.model

enum class Store { EPIC, STEAM, GOG }

/**
 * A single "free right now" (or "free soon") offer, normalized across all
 * three stores so the rest of the app never has to care which store it
 * came from.
 */
data class Game(
    val id: String,
    val store: Store,
    val title: String,
    val coverUrl: String,
    val storeUrl: String,
    val originalPrice: String?,
    val startDate: Long?,      // epoch millis; null if already free / unknown
    val endDate: Long?,        // epoch millis; null if the store doesn't expose one
    val isUpcoming: Boolean = false
)
