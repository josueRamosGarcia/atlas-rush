package com.atlasrush.app.auth.service

enum class StartDestination { LOGIN, HOME, NEEDS_CONNECTION }

/** Decide a dónde ir después del Splash. */
object StartupDecider {
    fun decide(hasSession: Boolean, cachedCountries: Int): StartDestination = when {
        !hasSession -> StartDestination.LOGIN
        cachedCountries > 0 -> StartDestination.HOME
        // Hay sesión pero nunca se descargaron los países: hace falta internet una vez.
        else -> StartDestination.NEEDS_CONNECTION
    }
}
