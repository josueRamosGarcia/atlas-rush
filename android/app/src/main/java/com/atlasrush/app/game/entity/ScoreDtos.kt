package com.atlasrush.app.game.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Cuerpo de `POST /scores`. */
@Serializable
data class ScoreRequestDto(
    val mode: String,
    val level: Int,
    val correct: Int,
    val total: Int,
    val points: Int,
    @SerialName("max_combo") val maxCombo: Int,
    @SerialName("game_over") val gameOver: Boolean,
    @SerialName("duration_sec") val durationSec: Int,
)

/** Respuesta de `POST /scores` (solo lo que la app usa). */
@Serializable
data class ScoreResponseDto(
    val stars: Int,
    @SerialName("new_total_points") val newTotalPoints: Int,
)

fun PendingScoreEntity.toRequest() = ScoreRequestDto(
    mode = mode,
    level = level,
    correct = correct,
    total = total,
    points = points,
    maxCombo = maxCombo,
    gameOver = gameOver,
    durationSec = durationSec,
)

fun GameResult.toPendingScore(owner: String, now: Long) = PendingScoreEntity(
    owner = owner,
    mode = mode.name,
    level = level.number,
    correct = correct,
    total = total,
    points = points,
    maxCombo = maxCombo,
    gameOver = gameOver,
    durationSec = durationSec,
    createdAt = now,
)

fun GameResult.toHistory(owner: String, now: Long) = GameHistoryEntity(
    owner = owner,
    mode = mode.name,
    level = level.number,
    correct = correct,
    total = total,
    points = points,
    stars = stars,
    maxCombo = maxCombo,
    gameOver = gameOver,
    playedAt = now,
)
