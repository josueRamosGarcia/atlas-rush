package com.atlasrush.app.profile.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Perfil que devuelve la API. Las demás estadísticas se usan en la Fase 4. */
@Serializable
data class PlayerDto(
    val username: String,
    @SerialName("total_points") val totalPoints: Int,
)
