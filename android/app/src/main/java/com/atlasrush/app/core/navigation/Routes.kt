package com.atlasrush.app.core.navigation

import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val RANKING = "ranking"
    const val ATLAS = "atlas"
    const val PROFILE = "profile"
    const val CAMPAIGN = "campaign"
    const val LEVELS = "levels/{mode}"
    const val GAME = "game/{mode}/{level}"
    const val RESULT = "result"
    const val COUNTRY = "country/{code}"
    const val DAILY = "daily"
    const val REVIEW = "review"

    fun levels(mode: GameMode) = "levels/${mode.name}"
    fun game(mode: GameMode, level: Level) = "game/${mode.name}/${level.number}"
    fun country(code: String) = "country/$code"

    /** Pantallas que se pueden ver sin haber iniciado sesión. */
    val PUBLIC = setOf(SPLASH, LOGIN, REGISTER)
}
