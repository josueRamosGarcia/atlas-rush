package com.atlasrush.app.daily.repository

import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.daily.entity.DailyAnswer
import com.atlasrush.app.daily.entity.DailyAnswerDto
import com.atlasrush.app.daily.entity.DailyChallenge
import com.atlasrush.app.daily.entity.DailyChallengeDto
import com.atlasrush.app.daily.entity.DailyQuestion
import com.atlasrush.app.daily.entity.DailyStatus
import com.atlasrush.app.daily.entity.DailySubmitRequestDto
import com.atlasrush.app.daily.entity.DailySubmitResponseDto
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.entity.QuestionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Lo que trae el reto de hoy: se puede jugar o ya se jugó. */
sealed interface DailyLoad {
    data class Playable(val challenge: DailyChallenge) : DailyLoad
    data object AlreadyPlayed : DailyLoad
}

/** Reto diario: siempre necesita internet porque el servidor genera y califica las preguntas. */
class DailyRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) {
    private val _status = MutableStateFlow(DailyStatus.UNKNOWN)

    /** Estado para la tarjeta del Inicio. */
    val status: StateFlow<DailyStatus> = _status.asStateFlow()

    suspend fun load(): ApiResult<DailyLoad> {
        val result = safeApiCall { api.daily() }
        return when (result) {
            is ApiResult.Failure -> {
                _status.value = DailyStatus.OFFLINE
                result
            }
            is ApiResult.Success -> {
                val dto = result.data
                if (dto.alreadyPlayed) {
                    _status.value = DailyStatus.PLAYED
                    ApiResult.Success(DailyLoad.AlreadyPlayed)
                } else {
                    _status.value = DailyStatus.AVAILABLE
                    ApiResult.Success(DailyLoad.Playable(dto.toChallenge()))
                }
            }
        }
    }

    /** Solo averigua si hoy está disponible (para la tarjeta del Inicio). */
    suspend fun refreshStatus() {
        if (sessionStore.currentToken() == null) return
        _status.value = DailyStatus.UNKNOWN
        load()
    }

    suspend fun submit(answers: List<DailyAnswer>): ApiResult<DailySubmitResponseDto> {
        val request = DailySubmitRequestDto(
            answers.map { DailyAnswerDto(it.questionId, it.outcome.selectedCode, it.timeLeftSec) },
        )
        val result = safeApiCall { api.submitDaily(request) }
        val http = (result as? ApiResult.Failure)?.error as? ApiError.Http
        if (result is ApiResult.Success || http?.code == 409) _status.value = DailyStatus.PLAYED
        // Los puntos del reto ya están sumados en el servidor: se refresca el total local.
        if (result is ApiResult.Success) {
            (safeApiCall { api.me() } as? ApiResult.Success)?.let { sessionStore.updateTotalPoints(it.data.totalPoints) }
        }
        return result
    }
}

internal fun DailyChallengeDto.toChallenge() = DailyChallenge(
    date = date,
    secondsPerQuestion = secondsPerQuestion,
    questions = questions.mapNotNull { dto ->
        val type = QuestionType.entries.find { it.name == dto.type } ?: return@mapNotNull null
        DailyQuestion(dto.id, Question(type, dto.countryCode, dto.options))
    },
)
