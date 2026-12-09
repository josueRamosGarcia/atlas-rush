package com.atlasrush.app.profile.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Una partida del historial que devuelve `GET /scores/me`. */
@Serializable
data class ScoreHistoryDto(
    val mode: String,
    val level: Int,
    val correct: Int,
    val total: Int,
    val points: Int,
    val stars: Int,
    @SerialName("max_combo") val maxCombo: Int = 0,
    @SerialName("game_over") val gameOver: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
)

/** Partida lista para pintar en el historial (viene de la API o de Room). */
data class HistoryItem(
    val mode: String,
    val level: Int,
    val correct: Int,
    val total: Int,
    val points: Int,
    val stars: Int,
    val gameOver: Boolean,
)

fun ScoreHistoryDto.toItem() = HistoryItem(mode, level, correct, total, points, stars, gameOver)
