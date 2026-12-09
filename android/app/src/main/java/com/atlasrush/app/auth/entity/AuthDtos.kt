package com.atlasrush.app.auth.entity

import com.atlasrush.app.profile.entity.PlayerDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CredentialsDto(val username: String, val password: String)

@Serializable
data class AuthResponseDto(
    @SerialName("access_token") val accessToken: String,
    val player: PlayerDto,
)
