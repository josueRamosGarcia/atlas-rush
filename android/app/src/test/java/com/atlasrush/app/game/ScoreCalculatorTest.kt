package com.atlasrush.app.game

import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.service.ScoreCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreCalculatorTest {

    @Test
    fun multiplicadorSegunLaRacha() {
        // Racha 0–2 → ×1, 3–5 → ×2, 6 o más → ×3.
        val expected = mapOf(0 to 1, 2 to 1, 3 to 2, 5 to 2, 6 to 3, 20 to 3)
        expected.forEach { (streak, multiplier) ->
            assertEquals("racha $streak", multiplier, ScoreCalculator.multiplier(streak))
        }
    }

    @Test
    fun puntosConLaFormulaDelPlan() {
        // (100 + 10 × segundos) × multiplicador
        assertEquals(250, ScoreCalculator.pointsFor(15, 0, Level.AMERICAS))
        assertEquals(100, ScoreCalculator.pointsFor(0, 0, Level.AMERICAS))
        assertEquals(400, ScoreCalculator.pointsFor(10, 3, Level.OCEANIA))
        assertEquals(540, ScoreCalculator.pointsFor(8, 6, Level.WORLD))
    }

    @Test
    fun elMaximoPorPreguntaEs750() {
        assertEquals(750, ScoreCalculator.pointsFor(15, 6, Level.AMERICAS))
        // Con el comodín +5 s quedan más segundos, pero no se pasa del máximo.
        assertEquals(750, ScoreCalculator.pointsFor(20, 6, Level.AMERICAS))
        assertEquals(ScoreCalculator.MAX_POINTS_PER_QUESTION, ScoreCalculator.pointsFor(99, 99, Level.AMERICAS))
    }

    @Test
    fun segundosNegativosCuentanComoCero() {
        assertEquals(100, ScoreCalculator.pointsFor(-3, 0, Level.EUROPE))
    }

    @Test
    fun estrellasSegunErrores() {
        assertEquals(3, ScoreCalculator.stars(correct = 10, total = 10, gameOver = false))
        assertEquals(2, ScoreCalculator.stars(correct = 9, total = 10, gameOver = false))
        assertEquals(1, ScoreCalculator.stars(correct = 8, total = 10, gameOver = false))
        assertEquals(0, ScoreCalculator.stars(correct = 7, total = 10, gameOver = false))
    }

    @Test
    fun gameOverYPartidaVaciaDanCeroEstrellas() {
        assertEquals(0, ScoreCalculator.stars(correct = 5, total = 8, gameOver = true))
        assertEquals(0, ScoreCalculator.stars(correct = 0, total = 0, gameOver = false))
    }

    @Test
    fun desbloqueoDeNiveles() {
        assertTrue("el nivel 1 siempre está abierto", ScoreCalculator.isUnlocked(Level.AMERICAS, emptyMap()))
        assertFalse(ScoreCalculator.isUnlocked(Level.EUROPE, emptyMap()))
        assertFalse(ScoreCalculator.isUnlocked(Level.EUROPE, mapOf(1 to 0)))
        assertTrue(ScoreCalculator.isUnlocked(Level.EUROPE, mapOf(1 to 1)))
        assertTrue(ScoreCalculator.isUnlocked(Level.WORLD, mapOf(5 to 3)))
        assertFalse("se necesita el nivel anterior, no otro", ScoreCalculator.isUnlocked(Level.ASIA, mapOf(1 to 3)))
    }

    @Test
    fun tablaDeNiveles() {
        val expected = listOf(
            Triple(1, "Americas", 15),
            Triple(2, "Europe", 13),
            Triple(3, "Asia", 12),
            Triple(4, "Africa", 11),
            Triple(5, "Oceania", 10),
            Triple(6, null, 8),
        )
        expected.forEach { (number, region, seconds) ->
            val level = Level.fromNumber(number)
            assertEquals(region, level.region)
            assertEquals(seconds, level.secondsPerQuestion)
        }
    }
}
