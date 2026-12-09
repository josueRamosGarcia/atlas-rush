package com.atlasrush.app.game.repository

import com.atlasrush.app.game.entity.GameResult

/**
 * Guarda en memoria la última partida terminada para pasarla de la pantalla de juego a la de
 * resultados. [take] la entrega una sola vez, así el puntaje nunca se envía dos veces.
 */
class LastGameStore {
    private var result: GameResult? = null

    fun save(result: GameResult) {
        this.result = result
    }

    fun take(): GameResult? = result.also { result = null }
}
