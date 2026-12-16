package com.additionalany.app.data.model

/**
 * Enrichment data for the details sheet. Only Steam's API reliably exposes
 * screenshots / genres / requirements, so for Epic and GOG titles this will
 * currently come back null -- matching the known limitation called out in
 * the original feature list.
 */
data class GameDetails(
    val id: String,
    val description: String,
    val screenshots: List<String>,
    val genres: List<String>,
    val features: List<String>,
    val minimumRequirements: String?
)
