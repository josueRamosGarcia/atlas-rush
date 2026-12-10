package com.atlasrush.app.countries

import com.atlasrush.app.countries.ui.formatCoordinates
import org.junit.Assert.assertEquals
import org.junit.Test

class CoordinatesFormatTest {
    @Test
    fun mexicoEnEspanolUsaOesteConO() {
        assertEquals("23.00° N, 102.00° O", formatCoordinates(23.0, -102.0, "es"))
    }

    @Test
    fun mexicoEnInglesUsaWestConW() {
        assertEquals("23.00° N, 102.00° W", formatCoordinates(23.0, -102.0, "en"))
    }

    @Test
    fun hemisferioSurYEste() {
        assertEquals("27.00° S, 133.00° E", formatCoordinates(-27.0, 133.0, "es"))
    }
}
