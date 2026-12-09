package com.atlasrush.app.auth

import com.atlasrush.app.auth.service.StartDestination
import com.atlasrush.app.auth.service.StartupDecider
import org.junit.Assert.assertEquals
import org.junit.Test

class StartupDeciderTest {
    @Test
    fun sinSesionVaALogin() {
        assertEquals(StartDestination.LOGIN, StartupDecider.decide(false, 194))
    }

    @Test
    fun conSesionYCacheEntraAunqueNoHayaRed() {
        assertEquals(StartDestination.HOME, StartupDecider.decide(true, 194))
    }

    @Test
    fun conSesionSinCacheNecesitaRed() {
        assertEquals(StartDestination.NEEDS_CONNECTION, StartupDecider.decide(true, 0))
    }
}
