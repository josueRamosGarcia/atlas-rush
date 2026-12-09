package com.atlasrush.app.game.service

import com.atlasrush.app.game.entity.MistakeEntity
import com.atlasrush.app.game.entity.QuestionType

/**
 * Reglas de "Repasar errores" (§1.4): cada fallo (país + tipo) entra a la lista y sale
 * después de 2 aciertos seguidos en el repaso.
 */
object MistakeRules {
    const val CORRECT_TO_CLEAR = 2

    /** Fallo en una partida o en el repaso: suma un error y reinicia los aciertos seguidos. */
    fun afterWrong(
        existing: MistakeEntity?,
        owner: String,
        countryCode: String,
        type: QuestionType,
        now: Long,
    ): MistakeEntity = MistakeEntity(
        owner = owner,
        countryCode = countryCode,
        type = type.name,
        timesWrong = (existing?.timesWrong ?: 0) + 1,
        correctStreak = 0,
        lastWrongAt = now,
    )

    /** Acierto en el repaso. Devuelve null si ya lo dominó y debe salir de la lista. */
    fun afterReviewCorrect(existing: MistakeEntity): MistakeEntity? {
        val streak = existing.correctStreak + 1
        return if (streak >= CORRECT_TO_CLEAR) null else existing.copy(correctStreak = streak)
    }
}
