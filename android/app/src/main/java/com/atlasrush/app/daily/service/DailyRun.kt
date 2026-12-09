package com.atlasrush.app.daily.service

import com.atlasrush.app.daily.entity.DailyAnswer
import com.atlasrush.app.daily.entity.DailyChallenge
import com.atlasrush.app.daily.entity.DailyQuestion
import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.service.ScoreCalculator

/**
 * Una jugada del reto diario (sin Android, para poder probarla): 10 preguntas, sin vidas,
 * mismos puntos y combos que la campaña. El servidor vuelve a calificar todo; estos
 * números solo sirven para mostrar el avance mientras se juega.
 */
class DailyRun(private val challenge: DailyChallenge) {
    private val _answers = mutableListOf<DailyAnswer>()

    val answers: List<DailyAnswer> get() = _answers
    val total: Int get() = challenge.questions.size
    val secondsPerQuestion: Int get() = challenge.secondsPerQuestion

    var points = 0
        private set
    var correct = 0
        private set
    var streak = 0
        private set
    var maxCombo = 0
        private set

    /** Índice de la pregunta actual (0 = primera). */
    val index: Int get() = _answers.size
    val isFinished: Boolean get() = index >= total
    val currentQuestion: DailyQuestion get() = challenge.questions[index]

    /** Multiplicador que tendrá el próximo acierto. */
    val multiplier: Int get() = ScoreCalculator.multiplier(streak)

    /** Responde la pregunta actual. [code] = null si se acabó el tiempo. Devuelve null si ya terminó. */
    fun answer(code: String?, secondsLeft: Int): AnswerOutcome? {
        if (isFinished) return null
        val question = currentQuestion
        val isCorrect = code != null && code == question.question.answerCode
        val seconds = secondsLeft.coerceIn(0, secondsPerQuestion)
        val earned = if (isCorrect) ScoreCalculator.pointsFor(seconds, streak, secondsPerQuestion) else 0
        if (isCorrect) {
            correct++
            streak++
            maxCombo = maxOf(maxCombo, streak)
        } else {
            streak = 0
        }
        points += earned
        val outcome = AnswerOutcome(code, question.question.answerCode, isCorrect, earned)
        _answers += DailyAnswer(question.id, outcome, seconds)
        return outcome
    }
}
