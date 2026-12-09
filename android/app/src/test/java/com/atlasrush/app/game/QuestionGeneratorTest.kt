package com.atlasrush.app.game

import com.atlasrush.app.game.GameFixtures.country
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.entity.QuestionType
import com.atlasrush.app.game.service.QuestionGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuestionGeneratorTest {
    // 20 de América, 15 de Europa y solo 3 de Oceanía (para probar el relleno).
    private val countries =
        (1..20).map { country("AM$it", "Americas") } +
            (1..15).map { country("EU$it", "Europe") } +
            (1..3).map { country("OC$it", "Oceania") }
    private val byCode = countries.associateBy { it.code }

    private fun generator(seed: Int = 7) = QuestionGenerator(countries, Random(seed))

    @Test
    fun generaDiezPreguntasMasUnaDeReservaSinRepetirPais() {
        val questions = generator().generate(GameMode.FLAG_TO_COUNTRY, Level.AMERICAS)
        assertEquals(11, questions.size)
        assertEquals(11, questions.map { it.answerCode }.toSet().size)
    }

    @Test
    fun lasRespuestasSonDeLaRegionDelNivel() {
        val questions = generator().generate(GameMode.FLAG_TO_COUNTRY, Level.EUROPE)
        assertTrue(questions.all { byCode.getValue(it.answerCode).region == "Europe" })
    }

    @Test
    fun cuatroOpcionesDistintasConLaCorrecta() {
        repeat(20) { seed ->
            generator(seed).generate(GameMode.MIXED, Level.AMERICAS).forEach { question ->
                assertEquals(4, question.options.size)
                assertEquals(4, question.options.toSet().size)
                assertTrue(question.answerCode in question.options)
            }
        }
    }

    @Test
    fun losDistractoresSonDeLaMismaRegion() {
        repeat(20) { seed ->
            generator(seed).generate(GameMode.COUNTRY_TO_FLAG, Level.EUROPE).forEach { question ->
                assertTrue(question.options.all { byCode.getValue(it).region == "Europe" })
            }
        }
    }

    @Test
    fun siNoAlcanzaLaRegionSeCompletaConOtras() {
        // Oceanía de prueba tiene 3 países: cada pregunta solo tiene 2 distractores de la región.
        val questions = generator().generate(GameMode.FLAG_TO_COUNTRY, Level.OCEANIA)
        assertEquals("no hay más países que preguntar", 3, questions.size)
        questions.forEach { question ->
            assertEquals(4, question.options.toSet().size)
            val regions = question.options.map { byCode.getValue(it).region }
            assertEquals("usa todos los de su región", 3, regions.count { it == "Oceania" })
        }
    }

    @Test
    fun elNivelMundoUsaTodasLasRegiones() {
        val answers = (0 until 10).flatMap { seed ->
            generator(seed).generate(GameMode.FLAG_TO_COUNTRY, Level.WORLD).map { it.answerCode }
        }
        val regions = answers.map { byCode.getValue(it).region }.toSet()
        assertEquals(setOf("Americas", "Europe", "Oceania"), regions)
    }

    @Test
    fun unModoFijoUsaSiempreSuTipo() {
        val questions = generator().generate(GameMode.COUNTRY_TO_CAPITAL, Level.AMERICAS)
        assertTrue(questions.all { it.type == QuestionType.COUNTRY_TO_CAPITAL })
    }

    @Test
    fun elModoMixtoMezclaLosTresTipos() {
        val types = (0 until 5).flatMap { seed ->
            generator(seed).generate(GameMode.MIXED, Level.AMERICAS).map { it.type }
        }.toSet()
        assertEquals(QuestionType.entries.toSet(), types)
    }

    @Test
    fun conLaMismaSemillaSaleLoMismo() {
        assertEquals(
            generator(3).generate(GameMode.MIXED, Level.WORLD),
            generator(3).generate(GameMode.MIXED, Level.WORLD),
        )
    }

    @Test
    fun enCapitalesNoHayDosOpcionesConLaMismaCapital() {
        val twins = listOf(
            country("A", "Europe", capital = "Ciudad"),
            country("B", "Europe", capital = "Ciudad"),
        ) + (1..5).map { country("E$it", "Europe") }
        val question = QuestionGenerator(twins, Random(1)).questionFor(twins[0], QuestionType.COUNTRY_TO_CAPITAL)
        assertTrue("B" !in question.options)
    }
}
