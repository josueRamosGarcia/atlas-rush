package com.atlasrush.app.game

import com.atlasrush.app.game.entity.QuestionType
import com.atlasrush.app.game.service.MistakeRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MistakeRulesTest {
    private val type = QuestionType.COUNTRY_TO_CAPITAL

    @Test
    fun unFalloNuevoEntraALaLista() {
        val mistake = MistakeRules.afterWrong(null, "ana", "MX", type, now = 100)
        assertEquals(1, mistake.timesWrong)
        assertEquals(0, mistake.correctStreak)
        assertEquals("COUNTRY_TO_CAPITAL", mistake.type)
    }

    @Test
    fun saleTrasDosAciertosSeguidos() {
        val mistake = MistakeRules.afterWrong(null, "ana", "MX", type, now = 100)
        val first = MistakeRules.afterReviewCorrect(mistake)
        assertNotNull("con 1 acierto sigue en la lista", first)
        assertNull("con 2 aciertos seguidos sale", MistakeRules.afterReviewCorrect(first!!))
    }

    @Test
    fun unFalloReiniciaLosAciertosSeguidos() {
        val mistake = MistakeRules.afterWrong(null, "ana", "MX", type, now = 100)
        val oneCorrect = MistakeRules.afterReviewCorrect(mistake)!!
        val wrongAgain = MistakeRules.afterWrong(oneCorrect, "ana", "MX", type, now = 200)
        assertEquals(2, wrongAgain.timesWrong)
        assertEquals(0, wrongAgain.correctStreak)
        assertNotNull("tras el fallo necesita otros 2 aciertos", MistakeRules.afterReviewCorrect(wrongAgain))
    }
}
