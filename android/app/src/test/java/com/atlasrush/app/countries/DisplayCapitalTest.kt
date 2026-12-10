package com.atlasrush.app.countries

import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.displayCapital
import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayCapitalTest {
    private fun mexico(capitalEs: String) =
        CountryEntity("MX", "Mexico", "México", "Mexico City", "Americas", "North America", 23.0, -102.0, 1.0, "", capitalEs)

    @Test
    fun enEspanolUsaLaCapitalTraducida() {
        assertEquals("Ciudad de México", mexico("Ciudad de México").displayCapital("es"))
    }

    @Test
    fun enInglesUsaLaCapitalOriginal() {
        assertEquals("Mexico City", mexico("Ciudad de México").displayCapital("en"))
    }

    @Test
    fun sinTraduccionUsaLaDeIngles() {
        assertEquals("Mexico City", mexico("").displayCapital("es"))
    }
}
