package com.atlasrush.app.game.entity

import androidx.room.Entity

/** Pregunta fallada, para "Repasar errores". */
@Entity(tableName = "mistakes", primaryKeys = ["countryCode", "type"])
data class MistakeEntity(
    val countryCode: String,
    val type: String,
    val timesWrong: Int,
    val correctStreak: Int,
    val lastWrongAt: Long,
)
