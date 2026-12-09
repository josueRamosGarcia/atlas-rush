package com.atlasrush.app.game

import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.repository.LastGameStore
import com.atlasrush.app.game.service.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LastGameStoreTest {
    @Test
    fun elResultadoSeEntregaUnaSolaVez() {
        val engine = GameEngine(GameMode.MIXED, Level.ASIA, GameFixtures.questions(1))
        engine.answer("Q1", 12)
        val store = LastGameStore()
        store.save(engine.result(5))

        assertEquals(1, store.take()?.correct)
        assertNull("así el puntaje no se envía dos veces", store.take())
    }
}
