package com.atlasrush.app.profile

import com.atlasrush.app.profile.entity.PlayerTitle
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerTitleTest {
    @Test
    fun cambiaDeTituloEnLosLimites() {
        val expected = mapOf(
            0 to PlayerTitle.TOURIST,
            4_999 to PlayerTitle.TOURIST,
            5_000 to PlayerTitle.EXPLORER,
            20_000 to PlayerTitle.CARTOGRAPHER,
            50_000 to PlayerTitle.AMBASSADOR,
            100_000 to PlayerTitle.ATLAS_MASTER,
        )
        expected.forEach { (points, title) ->
            assertEquals("$points puntos", title, PlayerTitle.fromPoints(points))
        }
    }

    @Test
    fun elProgresoHaciaElSiguienteTituloVaDeCeroAUno() {
        assertEquals(0f, PlayerTitle.TOURIST.progress(0), 0.001f)
        assertEquals(0.5f, PlayerTitle.TOURIST.progress(2_500), 0.001f)
        assertEquals(0.5f, PlayerTitle.EXPLORER.progress(12_500), 0.001f)
        assertEquals(1f, PlayerTitle.ATLAS_MASTER.progress(500_000), 0.001f)
        assertEquals(PlayerTitle.EXPLORER, PlayerTitle.TOURIST.next)
        assertEquals(null, PlayerTitle.ATLAS_MASTER.next)
    }
}
