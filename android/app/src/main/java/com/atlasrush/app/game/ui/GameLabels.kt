package com.atlasrush.app.game.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.ui.graphics.vector.ImageVector
import com.atlasrush.app.R
import com.atlasrush.app.game.entity.GameMode

@get:StringRes
val GameMode.label: Int
    get() = when (this) {
        GameMode.FLAG_TO_COUNTRY -> R.string.mode_flag_to_country
        GameMode.COUNTRY_TO_CAPITAL -> R.string.mode_country_to_capital
        GameMode.COUNTRY_TO_FLAG -> R.string.mode_country_to_flag
        GameMode.MIXED -> R.string.mode_mixed
    }

@get:StringRes
val GameMode.description: Int
    get() = when (this) {
        GameMode.FLAG_TO_COUNTRY -> R.string.mode_flag_to_country_description
        GameMode.COUNTRY_TO_CAPITAL -> R.string.mode_country_to_capital_description
        GameMode.COUNTRY_TO_FLAG -> R.string.mode_country_to_flag_description
        GameMode.MIXED -> R.string.mode_mixed_description
    }

val GameMode.icon: ImageVector
    get() = when (this) {
        GameMode.FLAG_TO_COUNTRY -> Icons.Filled.Flag
        GameMode.COUNTRY_TO_CAPITAL -> Icons.Filled.LocationCity
        GameMode.COUNTRY_TO_FLAG -> Icons.Filled.TravelExplore
        GameMode.MIXED -> Icons.Filled.Shuffle
    }
