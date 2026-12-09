package com.atlasrush.app.core.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val RANKING = "ranking"
    const val ATLAS = "atlas"
    const val PROFILE = "profile"
    const val CAMPAIGN = "campaign"
    const val DAILY = "daily"
    const val REVIEW = "review"

    /** Pantallas que se pueden ver sin haber iniciado sesión. */
    val PUBLIC = setOf(SPLASH, LOGIN, REGISTER)
}
