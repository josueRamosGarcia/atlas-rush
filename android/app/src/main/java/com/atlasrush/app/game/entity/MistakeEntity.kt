package com.atlasrush.app.game.entity

import androidx.room.Entity

/** Pregunta fallada, para "Repasar errores". [owner] = usuario dueño del dato. */
@Entity(tableName = "mistakes", primaryKeys = ["owner", "countryCode", "type"])
data class MistakeEntity(
    val owner: String,
    val countryCode: String,
    val type: String,
    val timesWrong: Int,
    val correctStreak: Int,
    val lastWrongAt: Long,
)
