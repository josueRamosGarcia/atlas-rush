package com.atlasrush.app.game

import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.entity.QuestionType

/** Datos de prueba compartidos por los tests del juego. */
object GameFixtures {
    fun country(code: String, region: String, capital: String = "Capital $code") = CountryEntity(
        code = code,
        nameEn = "Country $code",
        nameEs = "País $code",
        capital = capital,
        region = region,
        subregion = region,
        lat = 0.0,
        lng = 0.0,
        area = 1.0,
        flagEmoji = "",
    )

    /** Pregunta cuya respuesta correcta es "Q{n}" y las incorrectas "Q{n}-a/b/c". */
    fun question(n: Int, type: QuestionType = QuestionType.FLAG_TO_COUNTRY) =
        Question(type, "Q$n", listOf("Q$n", "Q$n-a", "Q$n-b", "Q$n-c"))

    /** [count] preguntas numeradas desde 1. */
    fun questions(count: Int) = (1..count).map { question(it) }
}
