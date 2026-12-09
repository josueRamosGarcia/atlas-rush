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

/** Idioma con el que se muestra la app: "en" o "es" (el selector llega en la Fase 5). */
@Composable
fun currentLanguage(): String =
    if (LocalConfiguration.current.locales[0].language == "en") "en" else "es"
