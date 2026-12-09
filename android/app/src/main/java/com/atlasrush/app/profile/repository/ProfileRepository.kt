package com.atlasrush.app.profile.repository

import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.core.session.SessionStore

class ProfileRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) {
    /** Usuario y puntos guardados en el celular (disponibles sin internet). */
    val session = sessionStore.session

    suspend fun refresh(): ApiResult<Unit> = safeApiCall {
        sessionStore.updateTotalPoints(api.me().totalPoints)
    }
}
