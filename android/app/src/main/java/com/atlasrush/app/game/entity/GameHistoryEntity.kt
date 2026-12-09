package com.atlasrush.app.game.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Partida jugada en este celular. */
@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val owner: String,
    val mode: String,
    val level: Int,
    val correct: Int,
    val total: Int,
    val points: Int,
    val stars: Int,
    val maxCombo: Int,
    val gameOver: Boolean,
    val playedAt: Long,
)
