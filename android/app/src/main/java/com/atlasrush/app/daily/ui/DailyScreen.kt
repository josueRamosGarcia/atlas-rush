package com.atlasrush.app.daily.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.ComingSoonView

@Composable
fun DailyScreen(modifier: Modifier = Modifier) {
    ComingSoonView(stringResource(R.string.home_daily), modifier)
}
