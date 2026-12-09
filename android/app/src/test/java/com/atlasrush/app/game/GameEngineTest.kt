package com.atlasrush.app.game

import com.atlasrush.app.game.GameFixtures.questions
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.service.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    /** Partida del nivel 1 (15 s) con 10 preguntas + 1 de reserva para "Saltar". */
    private fun engine(count: Int = 11) =
        GameEngine(GameMode.FLAG_TO_COUNTRY, Level.AMERICAS, questions(count), random = Random(1))

    private fun GameEngine.answerRight(secondsLeft: Int = 15) =
        answer(currentQuestion.answerCode, secondsLeft)!!.also { if (!isFinished) next() }

    private fun GameEngine.answerWrong() =
        answer(currentQuestion.answerCode + "-a", 10)!!.also { if (!isFinished) next() }

    @Test
    fun empiezaCon3VidasY10Preguntas() {
        val state = engine().state
        assertEquals(3, state.lives)
        assertEquals(10, state.totalQuestions)
        assertEquals(1, state.questionNumber)
        assertEquals(0, state.points)
    }

    @Test
    fun unAciertoDaPuntosSegunElTiempo() {
        val outcome = engine().answer("Q1", secondsLeft = 7)!!
        assertTrue(outcome.isCorrect)
        assertEquals(100 + 10 * 7, outcome.pointsEarned)
    }

    @Test
    fun losCombosMultiplicanLosPuntos() {
        val game = engine()
        val earned = (1..10).map { game.answerRight().pointsEarned }
        // Aciertos 1–3 → ×1 (250), 4–6 → ×2 (500), 7–10 → ×3 (750).
        assertEquals(listOf(250, 250, 250, 500, 500, 500, 750, 750, 750, 750), earned)
        assertEquals(5_250, game.state.points)
        assertEquals(10, game.state.maxCombo)
    }

    @Test
    fun unErrorQuitaVidaYReiniciaLaRacha() {
        val game = engine()
        repeat(4) { game.answerRight() }
        assertEquals(2, game.state.multiplier)

        val outcome = game.answerWrong()
        assertFalse(outcome.isCorrect)
        assertEquals(0, outcome.pointsEarned)
        assertEquals(2, game.state.lives)
        assertEquals(0, game.state.streak)
        assertEquals(1, game.state.multiplier)
        assertEquals(4, game.state.maxCombo)
        // El siguiente acierto vuelve a valer ×1.
        assertEquals(250, game.answerRight().pointsEarned)
    }

    @Test
    fun seAcaboElTiempoCuentaComoError() {
        val game = engine()
        val outcome = game.timeout()!!
        assertNull(outcome.selectedCode)
        assertFalse(outcome.isCorrect)
        assertEquals("Q1", outcome.correctCode)
        assertEquals(2, game.state.lives)
    }

    @Test
    fun conCeroVidasEsGameOverYGuardaLoGanado() {
        val game = engine()
        game.answerRight()
        game.answerWrong()
        game.answerWrong()
        game.answerWrong()

        assertTrue(game.isFinished)
        assertTrue(game.isGameOver)
        val result = game.result(durationSec = 30)
        assertTrue(result.gameOver)
        assertEquals(0, result.stars)
        assertEquals(1, result.correct)
        assertEquals("cuentan solo las preguntas respondidas", 4, result.total)
        assertEquals(250, result.points)
        assertEquals(listOf("Q2", "Q3", "Q4"), result.missed.map { it.answerCode })
    }

    @Test
    fun partidaPerfectaDa3Estrellas() {
        val game = engine()
        repeat(10) { game.answerRight() }
        assertTrue(game.isFinished)
        assertFalse(game.isGameOver)
        val result = game.result(60)
        assertEquals(3, result.stars)
        assertEquals(10, result.total)
        assertEquals(10, result.correct)
    }

    @Test
    fun estrellasConUnoYDosErrores() {
        val oneMistake = engine().apply { answerWrong(); repeat(9) { answerRight() } }
        assertEquals(2, oneMistake.result(60).stars)

        val twoMistakes = engine().apply { answerWrong(); answerWrong(); repeat(8) { answerRight() } }
        assertEquals(1, twoMistakes.result(60).stars)
        assertFalse(twoMistakes.isGameOver)
    }

    @Test
    fun noSePuedeResponderDosVecesLaMismaPregunta() {
        val game = engine()
        assertNotNull(game.answer("Q1", 10))
        assertNull("hasta llamar a next()", game.answer("Q1", 10))
        assertNull(game.timeout())
        game.next()
        assertEquals(2, game.state.questionNumber)
    }

    @Test
    fun alTerminarYaNoAvanza() {
        val game = engine()
        repeat(10) { game.answerRight() }
        game.next()
        assertNull(game.answer("Q10", 10))
        assertEquals(10, game.state.questionNumber)
    }

    @Test
    fun cincuentaCincuentaQuitaDosIncorrectasUnaVez() {
        val game = engine()
        val removed = game.useFiftyFifty()!!
        assertEquals(2, removed.size)
        assertFalse("nunca quita la correcta", "Q1" in removed)
        assertTrue(removed.all { it in game.currentQuestion.options })
        assertEquals(removed, game.state.removedOptions)
        assertNull("solo una vez por partida", game.useFiftyFifty())

        game.answerRight()
        assertTrue("la siguiente pregunta tiene sus 4 opciones", game.state.removedOptions.isEmpty())
    }

    @Test
    fun masCincoSegundosUnaVez() {
        val game = engine()
        assertTrue(game.useExtraTime())
        assertTrue(game.state.extraTimeUsed)
        assertFalse(game.useExtraTime())
    }

    @Test
    fun saltarCambiaLaPreguntaSinPerderVidaNiRacha() {
        val game = engine()
        repeat(3) { game.answerRight() }
        val before = game.state

        assertTrue(game.skip())
        val after = game.state
        assertNotEquals(before.question, after.question)
        assertEquals("Q11", after.question.answerCode)
        assertEquals(before.questionNumber, after.questionNumber)
        assertEquals(before.lives, after.lives)
        assertEquals(before.points, after.points)
        assertEquals(before.streak, after.streak)
        assertFalse("solo una vez por partida", game.skip())

        // La partida sigue teniendo 10 preguntas y la saltada no cuenta.
        repeat(7) { game.answerRight() }
        assertTrue(game.isFinished)
        assertEquals(10, game.result(60).total)
        assertEquals(3, game.result(60).stars)
    }

    @Test
    fun saltarSinPreguntaDeReservaNoHaceNada() {
        val game = engine(count = 10)
        assertFalse(game.skip())
        assertFalse(game.state.skipUsed)
    }

    @Test
    fun noSeUsanComodinesMientrasSeMuestraLaRespuesta() {
        val game = engine()
        game.answer("Q1", 10)
        assertNull(game.useFiftyFifty())
        assertFalse(game.useExtraTime())
        assertFalse(game.skip())
    }
}
