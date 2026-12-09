package com.atlasrush.app.ranking.entity

import kotlinx.serialization.Serializable

@Serializable
data class RankingEntryDto(val position: Int, val username: String, val points: Int)

@Serializable
data class MyPositionDto(val position: Int, val points: Int)

/** Respuesta de los 3 rankings (`me` solo viene si hay sesión y el jugador tiene puntos). */
@Serializable
data class RankingDto(
    val entries: List<RankingEntryDto> = emptyList(),
    val me: MyPositionDto? = null,
)

enum class RankingTab { GLOBAL, LEVEL, DAILY, ACTIVITY }
