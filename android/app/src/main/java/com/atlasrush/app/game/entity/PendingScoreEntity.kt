package com.atlasrush.app.game.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Puntaje que todavía no se pudo enviar a la API. Guarda su [owner] para que nunca se
 * envíe con la sesión de otra persona que use el mismo celular.
 */
@Entity(tableName = "pending_scores")
data class PendingScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val owner: String,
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
