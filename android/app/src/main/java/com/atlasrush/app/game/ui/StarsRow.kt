package com.atlasrush.app.game.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.theme.Amber

/** 3 estrellas, llenas según [stars]. */
@Composable
fun StarsRow(stars: Int, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    val description = stringResource(R.string.level_stars, stars)
    Row(modifier = modifier.semantics { contentDescription = description }) {
        repeat(3) { index ->
            Icon(
                if (index < stars) Icons.Filled.Star else Icons.Filled.StarOutline,
                contentDescription = null,
                tint = Amber,
                modifier = Modifier.size(size),
            )
        }
    }
}
