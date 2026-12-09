package com.atlasrush.app.game.repository

import com.atlasrush.app.core.database.CountryDao
import com.atlasrush.app.core.database.GameHistoryDao
import com.atlasrush.app.core.database.PendingScoreDao
import com.atlasrush.app.core.database.ProgressDao
import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.GameResult
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.entity.PendingScoreEntity
import com.atlasrush.app.game.entity.ProgressEntity
import com.atlasrush.app.game.entity.ScoreResponseDto
import com.atlasrush.app.game.entity.toHistory
import com.atlasrush.app.game.entity.toPendingScore
import com.atlasrush.app.game.entity.toRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Qué pasó con el puntaje al terminar una partida. */
sealed interface ScoreSubmission {
    /** Llegó al servidor. */
    data class Sent(val newTotalPoints: Int) : ScoreSubmission

    /** No hubo conexión: quedó guardado y se enviará después. */
    data object Queued : ScoreSubmission

    /** El servidor no lo aceptó (no debería pasar si las reglas coinciden). */
    data object Rejected : ScoreSubmission
}

/**
 * Puntajes (con cola offline), progreso de la campaña e historial local.
 * Todo se guarda con el usuario actual como dueño ("owner").
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
    private val countryDao: CountryDao,
    private val pendingDao: PendingScoreDao,
    private val historyDao: GameHistoryDao,
    private val progressDao: ProgressDao,
) {
    /** Evita enviar el mismo pendiente dos veces si se sincroniza desde dos lugares a la vez. */
    private val syncMutex = Mutex()

    private val owner: Flow<String?> = sessionStore.session.map { it?.username }.distinctUntilChanged()

    private suspend fun currentOwner(): String? = owner.first()

    /** Los países guardados en el celular: de aquí salen las preguntas (funciona sin internet). */
    suspend fun countries(): List<CountryEntity> = countryDao.all()

    /** Mejores estrellas: modo → (número de nivel → estrellas). */
    val progress: Flow<Map<GameMode, Map<Int, Int>>> = owner.flatMapLatest { owner ->
        if (owner == null) {
            flowOf(emptyMap())
        } else {
            progressDao.observeForOwner(owner).map { rows ->
                rows.mapNotNull { row -> GameMode.entries.find { it.name == row.mode }?.let { it to row } }
                    .groupBy({ it.first }, { it.second.level to it.second.stars })
                    .mapValues { (_, levels) -> levels.toMap() }
            }
        }
    }

    /** Mejor puntaje anterior en este nivel, o null si nunca lo jugó en este celular. */
    suspend fun previousBest(mode: GameMode, level: Level): Int? {
        val owner = currentOwner() ?: return null
        return historyDao.bestPoints(owner, mode.name, level.number)
    }

    /** Guarda la partida en el celular y trata de enviarla; si no hay red queda en la cola. */
    suspend fun saveGame(result: GameResult): ScoreSubmission {
        val owner = currentOwner() ?: return ScoreSubmission.Rejected
        val now = System.currentTimeMillis()
        historyDao.insert(result.toHistory(owner, now))
        saveBestStars(owner, result.mode.name, result.level.number, result.stars)

        val score = result.toPendingScore(owner, now)
        return when (val response = send(score)) {
            is ApiResult.Success -> {
                sessionStore.updateTotalPoints(response.data.newTotalPoints)
                ScoreSubmission.Sent(response.data.newTotalPoints)
            }
            is ApiResult.Failure -> if (response.error.isRetryable()) {
                pendingDao.insert(score)
                ScoreSubmission.Queued
            } else {
                ScoreSubmission.Rejected
            }
        }
    }

    /** Envía los puntajes pendientes del usuario actual. Se detiene si se cae la conexión. */
    suspend fun syncPending() = syncMutex.withLock {
        val owner = currentOwner() ?: return@withLock
        for (score in pendingDao.forOwner(owner)) {
            when (val response = send(score)) {
                is ApiResult.Success -> {
                    pendingDao.delete(score)
                    sessionStore.updateTotalPoints(response.data.newTotalPoints)
                }
                is ApiResult.Failure -> {
                    if (response.error.isRetryable()) return@withLock
                    pendingDao.delete(score) // el servidor nunca lo aceptará: no se reintenta
                }
            }
        }
    }

    /** Junta el progreso del servidor con el local, quedándose con el máximo de cada nivel. */
    suspend fun syncProgress(): ApiResult<Unit> = safeApiCall {
        val owner = currentOwner() ?: return@safeApiCall
        api.progress().forEach { (mode, levels) ->
            levels.forEach { (level, stars) ->
                level.toIntOrNull()?.let { saveBestStars(owner, mode, it, stars) }
            }
        }
    }

    private suspend fun saveBestStars(owner: String, mode: String, level: Int, stars: Int) {
        val current = progressDao.find(owner, mode, level)?.stars ?: -1
        if (stars > current) progressDao.upsert(ProgressEntity(owner, mode, level, stars))
    }

    private suspend fun send(score: PendingScoreEntity): ApiResult<ScoreResponseDto> =
        safeApiCall { api.submitScore(score.toRequest()) }

    /** Errores que pueden arreglarse solos (sin red, servidor caído, sesión vencida). */
    private fun ApiError.isRetryable(): Boolean = when (this) {
        ApiError.NoConnection -> true
        is ApiError.Http -> code == 401 || code == 408 || code == 429 || code >= 500
        ApiError.Unexpected -> false
    }
}
