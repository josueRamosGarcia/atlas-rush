package com.atlasrush.app.countries.service

import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.CountryInfo
import com.atlasrush.app.countries.entity.WikipediaResponseDto
import com.atlasrush.app.countries.entity.displayName
import com.atlasrush.app.countries.repository.WikipediaApi

/** Ficha de un país con el resumen de Wikipedia. */
class CountryInfoService(private val api: WikipediaApi) {

    /** Devuelve null dentro de Success si Wikipedia no tiene la página o viene vacía. */
    suspend fun fetch(country: CountryEntity, language: String): ApiResult<CountryInfo?> = safeApiCall {
        toInfo(api.summary(WikipediaApi.urlFor(language), titleFor(country, language)))
    }

    companion object {
        /**
         * Países cuyo nombre corto lleva a otra página (desambiguación o la región).
         * Se encontraron revisando los 194 países en es.wikipedia y en.wikipedia.
         */
        private val SPECIAL_TITLES = mapOf(
            "es" to mapOf(
                "CD" to "República Democrática del Congo",
                "CG" to "República del Congo",
                "PW" to "Palaos",
                "FM" to "Estados Federados de Micronesia",
            ),
            "en" to mapOf(
                "CG" to "Republic of the Congo",
                "GE" to "Georgia (country)",
                "FM" to "Federated States of Micronesia",
            ),
        )

        fun titleFor(country: CountryEntity, language: String): String =
            SPECIAL_TITLES[language]?.get(country.code) ?: country.displayName(language)

        fun toInfo(response: WikipediaResponseDto): CountryInfo? {
            val page = response.query?.pages?.firstOrNull() ?: return null
            val extract = page.extract?.trim()
            if (page.missing || extract.isNullOrEmpty()) return null
            return CountryInfo(extract, page.thumbnail?.source)
        }
    }
}
