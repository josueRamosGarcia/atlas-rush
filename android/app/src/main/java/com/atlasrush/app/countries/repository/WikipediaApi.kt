package com.atlasrush.app.countries.repository

import com.atlasrush.app.countries.entity.WikipediaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

/** Wikipedia (MediaWiki Action API). La URL cambia según el idioma: es.wikipedia.org o en.wikipedia.org. */
interface WikipediaApi {
    @GET
    suspend fun summary(@Url url: String, @Query("titles") title: String): WikipediaResponseDto

    companion object {
        /** Intro en texto plano (4 oraciones) + imagen de 400 px, siguiendo redirecciones. */
        fun urlFor(language: String): String =
            "https://$language.wikipedia.org/w/api.php?action=query&format=json&formatversion=2" +
                "&prop=extracts%7Cpageimages&exintro=1&explaintext=1&exsentences=4&redirects=1" +
                "&piprop=thumbnail&pithumbsize=400"
    }
}
