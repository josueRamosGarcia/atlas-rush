package com.atlasrush.app.game.service

import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.entity.QuestionType
import kotlin.random.Random

/**
 * Crea preguntas a partir de los países guardados en el celular (funciona sin internet).
 * Recibe el [random] desde fuera para que las pruebas sean repetibles.
 */
class QuestionGenerator(
    private val countries: List<CountryEntity>,
    private val random: Random = Random.Default,
) {
    /**
     * Preguntas para una partida de campaña, sin repetir país. Por defecto genera 10 + 1 de
     * reserva, que es la que entra si el jugador usa el comodín "Saltar".
     */
    fun generate(
        mode: GameMode,
        level: Level,
        count: Int = ScoreCalculator.QUESTIONS_PER_GAME + SKIP_RESERVE,
    ): List<Question> {
        val pool = if (level.region == null) countries else countries.filter { it.region == level.region }
        return pool.shuffled(random)
            .take(count)
            .map { country -> questionFor(country, mode.questionType ?: QuestionType.entries.random(random)) }
    }

    /**
     * Una pregunta sobre [country]. Los 3 distractores son de su misma región (más difícil);
     * si no alcanzan, se completan con países de cualquier región.
     */
    fun questionFor(country: CountryEntity, type: QuestionType): Question {
        val candidates = countries.filter { it.code != country.code && it.isValidDistractor(country, type) }
        val (sameRegion, otherRegions) = candidates.partition { it.region == country.region }
        val distractors = sameRegion.shuffled(random).take(DISTRACTORS)
            .let { it + otherRegions.shuffled(random).take(DISTRACTORS - it.size) }
        val options = (distractors.map { it.code } + country.code).shuffled(random)
        return Question(type, country.code, options)
    }

    /** En las preguntas de capital, dos opciones con la misma capital serían confusas. */
    private fun CountryEntity.isValidDistractor(answer: CountryEntity, type: QuestionType): Boolean =
        type != QuestionType.COUNTRY_TO_CAPITAL || !capital.equals(answer.capital, ignoreCase = true)

    companion object {
        const val DISTRACTORS = 3
        const val SKIP_RESERVE = 1
    }
}
