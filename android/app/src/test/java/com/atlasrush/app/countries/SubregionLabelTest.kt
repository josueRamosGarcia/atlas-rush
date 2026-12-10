package com.atlasrush.app.countries

import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.subregionLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SubregionLabelTest {
    /** Las 24 subregiones que trae la semilla del backend. */
    private val datasetSubregions = listOf(
        "Australia and New Zealand",
        "Caribbean",
        "Central America",
        "Central Asia",
        "Central Europe",
        "Eastern Africa",
        "Eastern Asia",
        "Eastern Europe",
        "Melanesia",
        "Micronesia",
        "Middle Africa",
        "North America",
        "Northern Africa",
        "Northern Europe",
        "Polynesia",
        "South America",
        "South-Eastern Asia",
        "Southeast Europe",
        "Southern Africa",
        "Southern Asia",
        "Southern Europe",
        "Western Africa",
        "Western Asia",
        "Western Europe",
    )

    @Test
    fun todasLasSubregionesTienenTraduccion() {
        datasetSubregions.forEach { assertNotNull(it, subregionLabel(it)) }
    }

    @Test
    fun cadaSubregionTieneSuPropioTexto() {
        assertEquals(datasetSubregions.size, datasetSubregions.mapNotNull { subregionLabel(it) }.toSet().size)
    }

    @Test
    fun subregionDesconocidaDevuelveNull() {
        assertNull(subregionLabel("Atlantis"))
    }

    @Test
    fun ejemplo() {
        assertEquals(R.string.subregion_north_america, subregionLabel("North America"))
    }
}
