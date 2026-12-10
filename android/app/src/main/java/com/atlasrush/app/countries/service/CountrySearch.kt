package com.atlasrush.app.countries.service

import com.atlasrush.app.countries.entity.CountryEntity
import java.text.Normalizer

/** Búsqueda del Atlas: ignora mayúsculas y acentos y busca en nombre (es/en), capital y código. */
object CountrySearch {
    fun filter(countries: List<CountryEntity>, query: String, region: String?): List<CountryEntity> {
        val needle = normalize(query.trim())
        return countries.filter { country ->
            (region == null || country.region == region) &&
                (needle.isEmpty() || listOf(country.nameEs, country.nameEn, country.capital, country.capitalEs, country.code)
                    .any { normalize(it).contains(needle) })
        }
    }

    /** "México" → "mexico". */
    fun normalize(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
}
