package com.atlasrush.app.countries.entity

import kotlinx.serialization.Serializable

// Respuesta de la MediaWiki Action API con formatversion=2 (solo lo que se usa).

@Serializable
data class WikipediaResponseDto(val query: WikipediaQueryDto? = null)

@Serializable
data class WikipediaQueryDto(val pages: List<WikipediaPageDto> = emptyList())

@Serializable
data class WikipediaPageDto(
    val title: String = "",
    val missing: Boolean = false,
    val extract: String? = null,
    val thumbnail: WikipediaThumbnailDto? = null,
)

@Serializable
data class WikipediaThumbnailDto(val source: String)

/** Lo que la ficha muestra de Wikipedia. */
data class CountryInfo(val extract: String, val imageUrl: String?)
