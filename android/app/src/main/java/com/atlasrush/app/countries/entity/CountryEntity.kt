package com.atlasrush.app.countries.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Copia local de un país: permite jugar sin internet. */
@Entity(tableName = "countries")
data class CountryEntity(
    @PrimaryKey val code: String,
    val nameEn: String,
    val nameEs: String,
    val capital: String,
    val region: String,
    val subregion: String,
    val lat: Double,
    val lng: Double,
    val area: Double,
    val flagEmoji: String,
    /** Capital en español; vacía si la API todavía no la manda. */
    @ColumnInfo(defaultValue = "") val capitalEs: String = "",
)

/** Nombre del país en el idioma de la app ("es" o "en"). */
fun CountryEntity.displayName(language: String): String = if (language == "en") nameEn else nameEs

/** Capital en el idioma de la app; si falta la traducción, se usa la de inglés. */
fun CountryEntity.displayCapital(language: String): String =
    if (language == "en" || capitalEs.isBlank()) capital else capitalEs
