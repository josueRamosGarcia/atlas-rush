package com.atlasrush.app.core.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.atlasrush.app.R

/** Regiones del dataset, en el orden en que se muestran. */
val REGIONS = listOf("Americas", "Europe", "Asia", "Africa", "Oceania")

/** Nombre traducible de una región del dataset; null = "Mundo". */
@StringRes
fun regionLabel(region: String?): Int = when (region) {
    "Americas" -> R.string.region_americas
    "Europe" -> R.string.region_europe
    "Asia" -> R.string.region_asia
    "Africa" -> R.string.region_africa
    "Oceania" -> R.string.region_oceania
    else -> R.string.region_world
}

/** Texto traducido de una subregión del dataset; null si es una que la app no conoce. */
fun subregionLabel(subregion: String): Int? = when (subregion) {
    "Australia and New Zealand" -> R.string.subregion_australia_nz
    "Caribbean" -> R.string.subregion_caribbean
    "Central America" -> R.string.subregion_central_america
    "Central Asia" -> R.string.subregion_central_asia
    "Central Europe" -> R.string.subregion_central_europe
    "Eastern Africa" -> R.string.subregion_eastern_africa
    "Eastern Asia" -> R.string.subregion_eastern_asia
    "Eastern Europe" -> R.string.subregion_eastern_europe
    "Melanesia" -> R.string.subregion_melanesia
    "Micronesia" -> R.string.subregion_micronesia
    "Middle Africa" -> R.string.subregion_middle_africa
    "North America" -> R.string.subregion_north_america
    "Northern Africa" -> R.string.subregion_northern_africa
    "Northern Europe" -> R.string.subregion_northern_europe
    "Polynesia" -> R.string.subregion_polynesia
    "South America" -> R.string.subregion_south_america
    "South-Eastern Asia" -> R.string.subregion_south_eastern_asia
    "Southeast Europe" -> R.string.subregion_southeast_europe
    "Southern Africa" -> R.string.subregion_southern_africa
    "Southern Asia" -> R.string.subregion_southern_asia
    "Southern Europe" -> R.string.subregion_southern_europe
    "Western Africa" -> R.string.subregion_western_africa
    "Western Asia" -> R.string.subregion_western_asia
    "Western Europe" -> R.string.subregion_western_europe
    else -> null
}

/** Idioma con el que se muestra la app: "en" o "es". */
@Composable
fun currentLanguage(): String =
    if (LocalConfiguration.current.locales[0].language == "en") "en" else "es"
