package com.atlasrush.app.ranking.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Algo que pasó en el juego (`/events/activity`); el servidor manda el mensaje en es y en. */
@Serializable
data class ActivityDto(
    val username: String,
    val message: String,
    @SerialName("message_en") val messageEn: String,
)
