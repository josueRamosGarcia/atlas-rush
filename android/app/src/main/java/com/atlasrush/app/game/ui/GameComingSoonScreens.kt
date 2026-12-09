package com.atlasrush.app.game.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.ComingSoonView

@Composable
fun CampaignScreen(modifier: Modifier = Modifier) {
    ComingSoonView(stringResource(R.string.home_campaign), modifier)
}

@Composable
fun ReviewScreen(modifier: Modifier = Modifier) {
    ComingSoonView(stringResource(R.string.home_review), modifier)
}
