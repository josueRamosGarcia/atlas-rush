package com.atlasrush.app.game.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Puntaje que todavía no se pudo enviar a la API. */
@Entity(tableName = "pending_scores")
data class PendingScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val level: Int,
    val correct: Int,
    val total: Int,
    val points: Int,
    val maxCombo: Int,
    val gameOver: Boolean,
    val durationSec: Int,
    val createdAt: Long,
)
