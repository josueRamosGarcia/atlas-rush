package com.atlasrush.app.countries.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** País tal como llega de `GET /countries`. */
@Serializable
data class CountryDto(
    val code: String,
    @SerialName("name_en") val nameEn: String,
    @SerialName("name_es") val nameEs: String,
    val capital: String,
    val region: String,
    val subregion: String,
    val lat: Double,
    val lng: Double,
    val area: Double,
    @SerialName("flag_emoji") val flagEmoji: String,
    // Con valor por defecto: una API anterior que no lo mande sigue funcionando.
    @SerialName("capital_es") val capitalEs: String = "",
) {
    fun toEntity() = CountryEntity(
        code = code,
        nameEn = nameEn,
        nameEs = nameEs,
        capital = capital,
        region = region,
        subregion = subregion,
        lat = lat,
        lng = lng,
        area = area,
        flagEmoji = flagEmoji,
        capitalEs = capitalEs,
    )
}
