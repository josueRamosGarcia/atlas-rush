package com.atlasrush.app.daily.entity

import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.entity.Question
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DailyQuestionDto(
    val id: String,
    val type: String,
    @SerialName("country_code") val countryCode: String,
    val options: List<String>,
)

/** Respuesta de `GET /daily`. */
@Serializable
data class DailyChallengeDto(
    val date: String,
    @SerialName("seconds_per_question") val secondsPerQuestion: Int,
    @SerialName("already_played") val alreadyPlayed: Boolean,
    val questions: List<DailyQuestionDto>,
)

@Serializable
data class DailyAnswerDto(
    @SerialName("question_id") val questionId: String,
    @SerialName("answer_code") val answerCode: String?,
    @SerialName("time_left_sec") val timeLeftSec: Int,
)

/** Cuerpo de `POST /daily/submit`. */
@Serializable
data class DailySubmitRequestDto(val answers: List<DailyAnswerDto>)

/** Lo que el servidor calificó. */
@Serializable
data class DailySubmitResponseDto(val correct: Int, val points: Int, val position: Int)

/** Estado del reto de hoy para la tarjeta del Inicio. */
enum class DailyStatus { UNKNOWN, AVAILABLE, PLAYED, OFFLINE }

/** Pregunta del reto con su id (el servidor califica por id). */
data class DailyQuestion(val id: String, val question: Question)

/** Reto ya validado: preguntas listas para jugar. */
data class DailyChallenge(
    val date: String,
    val secondsPerQuestion: Int,
    val questions: List<DailyQuestion>,
)

/** Respuesta del jugador a una pregunta, tal como se envía. */
data class DailyAnswer(val questionId: String, val outcome: AnswerOutcome, val timeLeftSec: Int)
