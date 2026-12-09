package com.atlasrush.app.auth.repository

import com.atlasrush.app.auth.entity.AuthResponseDto
import com.atlasrush.app.auth.entity.CredentialsDto
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.core.session.SessionStore

class AuthRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) {
    suspend fun login(username: String, password: String): ApiResult<Unit> =
        startSession { api.login(CredentialsDto(username, password)) }

    suspend fun register(username: String, password: String): ApiResult<Unit> =
        startSession { api.register(CredentialsDto(username, password)) }

    suspend fun logout() = sessionStore.clear()

    private suspend fun startSession(request: suspend () -> AuthResponseDto): ApiResult<Unit> =
        safeApiCall {
            val response = request()
            sessionStore.save(
                token = response.accessToken,
                username = response.player.username,
                totalPoints = response.player.totalPoints,
            )
        }
}
