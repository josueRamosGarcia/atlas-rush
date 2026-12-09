package com.atlasrush.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = OceanBlue,
    onPrimary = Color.White,
    primaryContainer = OceanBlueContainer,
    onPrimaryContainer = OceanBlueDeep,
    secondary = Amber,
    onSecondary = AmberDeep,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberDeep,
    background = MapPaper,
    surface = MapPaper,
)

private val DarkColors = darkColorScheme(
    primary = OceanBlueLight,
    onPrimary = OceanBlueDeep,
    primaryContainer = OceanBlue,
    onPrimaryContainer = Color.White,
    secondary = AmberLight,
    onSecondary = AmberDeep,
    secondaryContainer = Color(0xFF5C4200),
    onSecondaryContainer = AmberContainer,
    background = NightSea,
    surface = NightSea,
)

@Composable
fun AtlasRushTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
