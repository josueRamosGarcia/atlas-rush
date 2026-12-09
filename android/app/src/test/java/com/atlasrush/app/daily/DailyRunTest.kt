package com.atlasrush.app.daily

import com.atlasrush.app.daily.entity.DailyChallenge
import com.atlasrush.app.daily.entity.DailyQuestion
import com.atlasrush.app.daily.service.DailyRun
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.entity.QuestionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyRunTest {
    private fun run(count: Int = 10) = DailyRun(
        DailyChallenge(
            date = "2026-12-07",
            secondsPerQuestion = 12,
            questions = List(count) { i ->
                DailyQuestion("2026-12-07-$i", Question(QuestionType.FLAG_TO_COUNTRY, "MX", listOf("MX", "BR", "PE", "CA")))
            },
        ),
    )

    @Test
    fun unAciertoRapidoDa220Puntos() {
        val run = run()
        // (100 + 10 × 12) × 1
        assertEquals(220, run.answer("MX", 12)?.pointsEarned)
        assertEquals(1, run.correct)
    }

    @Test
    fun elCuartoAciertoSeguidoVale_doble() {
        val run = run()
        repeat(3) { run.answer("MX", 10) }
        assertEquals(3, run.streak)
        assertEquals(2, run.multiplier)
        assertEquals((100 + 10 * 10) * 2, run.answer("MX", 10)?.pointsEarned)
    }

    @Test
    fun unErrorOUnTiempoAgotadoReiniciaLaRacha() {
        val run = run()
        repeat(3) { run.answer("MX", 10) }
        val wrong = run.answer("BR", 10)
        assertFalse(wrong!!.isCorrect)
        assertEquals(0, wrong.pointsEarned)
        assertEquals(0, run.streak)
        assertEquals(3, run.maxCombo)
        run.answer("MX", 5)
        assertEquals(1, run.streak)
        val timeout = run.answer(null, 0)
        assertFalse(timeout!!.isCorrect)
        assertEquals(0, run.streak)
    }

    @Test
    fun noHayVidasSeContestanLas10() {
        val run = run()
        repeat(10) { run.answer("BR", 3) } // 10 errores seguidos y sigue jugando
        assertTrue(run.isFinished)
        assertEquals(10, run.answers.size)
        assertEquals(0, run.points)
        assertNull(run.answer("MX", 3))
    }

    @Test
    fun losSegundosSeLimitanAlTiempoDelReto() {
        val run = run()
        run.answer("MX", 99)
        assertEquals(12, run.answers.first().timeLeftSec)
        assertEquals(220, run.points)
    }

    @Test
    fun guardaElIdDeCadaPreguntaParaElServidor() {
        val run = run()
        run.answer("MX", 8)
        run.answer(null, 0)
        assertEquals(listOf("2026-12-07-0", "2026-12-07-1"), run.answers.map { it.questionId })
        assertNull(run.answers[1].outcome.selectedCode)
    }
}
