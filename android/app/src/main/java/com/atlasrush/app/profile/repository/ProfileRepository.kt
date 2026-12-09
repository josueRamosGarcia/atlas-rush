package com.atlasrush.app.profile.repository

import com.atlasrush.app.core.database.GameHistoryDao
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.profile.entity.HistoryItem
import com.atlasrush.app.profile.entity.PlayerDto
import com.atlasrush.app.profile.entity.toItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class ProfileRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
    private val historyDao: GameHistoryDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** Usuario y puntos guardados en el celular (disponibles sin internet). */
    val session = sessionStore.session

    /** Últimas estadísticas que llegaron del servidor (para verlas sin internet). */
    val cachedStats: Flow<PlayerDto?> = sessionStore.profileCache.map { text ->
        text?.let { runCatching { json.decodeFromString<PlayerDto>(it) }.getOrNull() }
    }

    suspend fun refresh(): ApiResult<Unit> = safeApiCall {
        val me = api.me()
        sessionStore.updateTotalPoints(me.totalPoints)
        sessionStore.saveProfileCache(json.encodeToString(PlayerDto.serializer(), me))
    }

    /** Códigos de logros desbloqueados; null si no hay internet. */
    suspend fun achievements(): Set<String>? =
        (safeApiCall { api.achievements() } as? ApiResult.Success)?.data?.map { it.code }?.toSet()

    /** Historial: de la API si hay red; si no, el que se guardó en este celular (Room). */
    suspend fun history(): List<HistoryItem> {
        val remote = safeApiCall { api.myScores() }
        if (remote is ApiResult.Success) return remote.data.map { it.toItem() }
        val owner = sessionStore.session.first()?.username ?: return emptyList()
        return historyDao.observeRecent(owner).first().map {
            HistoryItem(it.mode, it.level, it.correct, it.total, it.points, it.stars, it.gameOver)
        }
    }
}
