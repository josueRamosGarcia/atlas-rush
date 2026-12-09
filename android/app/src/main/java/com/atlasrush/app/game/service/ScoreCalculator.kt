package com.atlasrush.app.game.service

import com.atlasrush.app.game.entity.Level

/**
 * Reglas de puntos, estrellas y desbloqueo (§1.4). Son las mismas que usa el servidor
 * (`backend/app/scores/service.py`), para que la app y la API siempre den el mismo resultado.
 */
object ScoreCalculator {
    const val LIVES = 3
    const val QUESTIONS_PER_GAME = 10
    const val MAX_POINTS_PER_QUESTION = 750

    /**
     * Multiplicador según los aciertos seguidos ANTES de la pregunta actual:
     * 0–2 → ×1, 3–5 → ×2, 6 o más → ×3. Es decir, el 4.º acierto seguido ya vale doble.
     */
    fun multiplier(streakBefore: Int): Int = when {
        streakBefore >= 6 -> 3
        streakBefore >= 3 -> 2
        else -> 1
    }

    /**
     * Puntos de un acierto: (100 + 10 × segundosRestantes) × multiplicador.
     * Los segundos se limitan al tiempo del nivel, así el comodín +5 s no rompe el máximo de 750.
     */
    fun pointsFor(secondsLeft: Int, streakBefore: Int, level: Level): Int =
        pointsFor(secondsLeft, streakBefore, level.secondsPerQuestion)

    /** Igual que arriba pero con el tiempo máximo dado (el reto diario usa 12 s). */
    fun pointsFor(secondsLeft: Int, streakBefore: Int, maxSeconds: Int): Int {
        val seconds = secondsLeft.coerceIn(0, maxSeconds)
        return (100 + 10 * seconds) * multiplier(streakBefore)
    }

    /**
     * Estrellas: Game Over = 0; 0 errores = 3; 1 error = 2; 2 errores = 1.
     * Con 3 errores ya no quedan vidas, así que también es 0 (igual que el servidor).
     */
    fun stars(correct: Int, total: Int, gameOver: Boolean): Int {
        val wrong = total - correct
        return when {
            gameOver || total == 0 || wrong >= LIVES -> 0
            wrong == 0 -> 3
            wrong == 1 -> 2
            else -> 1
        }
    }

    /**
     * El nivel 1 siempre está abierto; el nivel N+1 se abre con al menos 1★ en el nivel N
     * del mismo modo. [bestStars] = mejores estrellas por número de nivel en ese modo.
     */
    fun isUnlocked(level: Level, bestStars: Map<Int, Int>): Boolean =
        level.number == 1 || (bestStars[level.number - 1] ?: 0) >= 1
}
