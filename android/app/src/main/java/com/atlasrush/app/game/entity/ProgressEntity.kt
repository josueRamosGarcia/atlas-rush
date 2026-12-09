package com.atlasrush.app.game.entity

import androidx.room.Entity

/** Mejores estrellas por modo y nivel, para desbloquear niveles sin internet. */
@Entity(tableName = "progress", primaryKeys = ["mode", "level"])
data class ProgressEntity(
    val mode: String,
    val level: Int,
    val stars: Int,
)
