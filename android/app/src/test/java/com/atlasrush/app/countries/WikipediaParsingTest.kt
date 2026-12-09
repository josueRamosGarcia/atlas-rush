package com.atlasrush.app.countries

import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.WikipediaResponseDto
import com.atlasrush.app.countries.repository.WikipediaApi
import com.atlasrush.app.countries.service.CountryInfoService
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WikipediaParsingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun leeElResumenYLaImagen() {
        val response = json.decodeFromString<WikipediaResponseDto>(
            """{"batchcomplete":true,"query":{"pages":[{"pageid":1,"ns":0,"title":"México",
            "extract":"México es un país de América. ","thumbnail":{"source":"https://img/mx.png",
            "width":400,"height":300},"pageimage":"x.png"}]}}"""
        )
        val info = CountryInfoService.toInfo(response)!!
        assertEquals("México es un país de América.", info.extract)
        assertEquals("https://img/mx.png", info.imageUrl)
    }

    @Test
    fun paginaInexistenteDevuelveNull() {
        val response = json.decodeFromString<WikipediaResponseDto>(
            """{"batchcomplete":true,"query":{"pages":[{"ns":0,"title":"Xyz","missing":true}]}}"""
        )
        assertNull(CountryInfoService.toInfo(response))
    }

    @Test
    fun sinImagenSigueMostrandoElTexto() {
        val response = json.decodeFromString<WikipediaResponseDto>(
            """{"query":{"pages":[{"title":"Tonga","extract":"Tonga es un país."}]}}"""
        )
        assertNull(CountryInfoService.toInfo(response)!!.imageUrl)
    }

    @Test
    fun usaTitulosEspecialesParaNombresAmbiguos() {
        val georgia = CountryEntity("GE", "Georgia", "Georgia", "Tbilisi", "Asia", "Western Asia", 0.0, 0.0, 1.0, "")
        assertEquals("Georgia (country)", CountryInfoService.titleFor(georgia, "en"))
        assertEquals("Georgia", CountryInfoService.titleFor(georgia, "es"))
        val mexico = georgia.copy(code = "MX", nameEs = "México", nameEn = "Mexico")
        assertEquals("México", CountryInfoService.titleFor(mexico, "es"))
    }

    @Test
    fun laUrlUsaElIdiomaYLosParametrosDelPlan() {
        val url = WikipediaApi.urlFor("en")
        assertTrue(url.startsWith("https://en.wikipedia.org/w/api.php?"))
        listOf("exintro=1", "explaintext=1", "exsentences=4", "redirects=1", "pithumbsize=400", "formatversion=2")
            .forEach { assertTrue(it, url.contains(it)) }
    }
}
