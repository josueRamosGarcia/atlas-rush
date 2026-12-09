package com.atlasrush.app.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

/** Bandera desde FlagCDN a partir del código del país (p. ej. "MX"). */
@Composable
fun FlagImage(countryCode: String, contentDescription: String?, modifier: Modifier = Modifier) {
    AsyncImage(
        model = "https://flagcdn.com/w320/${countryCode.lowercase()}.png",
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
