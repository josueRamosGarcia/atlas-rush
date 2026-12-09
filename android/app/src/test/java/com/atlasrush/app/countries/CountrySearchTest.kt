package com.atlasrush.app.countries

import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.service.CountrySearch
import org.junit.Assert.assertEquals
import org.junit.Test

class CountrySearchTest {
    private fun country(code: String, es: String, en: String, capital: String, region: String) =
        CountryEntity(code, en, es, capital, region, region, 0.0, 0.0, 1.0, "")

    private val countries = listOf(
        country("MX", "México", "Mexico", "Mexico City", "Americas"),
        country("JP", "Japón", "Japan", "Tokyo", "Asia"),
        country("PE", "Perú", "Peru", "Lima", "Americas"),
    )

    private fun codes(query: String, region: String? = null) =
        CountrySearch.filter(countries, query, region).map { it.code }

    @Test
    fun sinFiltrosDevuelveTodos() = assertEquals(listOf("MX", "JP", "PE"), codes(""))

    @Test
    fun ignoraAcentosYMayusculas() {
        assertEquals(listOf("MX"), codes("MEXICO"))
        assertEquals(listOf("JP"), codes("japon"))
    }

    @Test
    fun buscaEnInglesYPorCapital() {
        assertEquals(listOf("JP"), codes("japan"))
        assertEquals(listOf("PE"), codes("lima"))
    }

    @Test
    fun filtraPorRegion() {
        assertEquals(listOf("MX", "PE"), codes("", "Americas"))
        assertEquals(emptyList<String>(), codes("tokyo", "Americas"))
    }
}
