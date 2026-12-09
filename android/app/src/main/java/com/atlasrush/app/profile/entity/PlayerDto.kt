package com.atlasrush.app.profile.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Perfil que devuelve la API. Login y registro solo traen usuario y puntos;
 * `GET /players/me` trae además las estadísticas (por eso tienen valor por defecto).
 */
@Serializable
data class PlayerDto(
    val username: String,
    @SerialName("total_points") val totalPoints: Int,
    @SerialName("games_played") val gamesPlayed: Int = 0,
    @SerialName("correct_answers") val correctAnswers: Int = 0,
    @SerialName("total_answers") val totalAnswers: Int = 0,
    @SerialName("best_combo") val bestCombo: Int = 0,
    /** Porcentaje de aciertos, de 0 a 100. */
    val accuracy: Double = 0.0,
)
