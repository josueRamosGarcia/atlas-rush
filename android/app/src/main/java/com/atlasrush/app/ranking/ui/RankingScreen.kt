package com.atlasrush.app.ranking.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.ComingSoonView

@Composable
fun RankingScreen(modifier: Modifier = Modifier) {
    ComingSoonView(stringResource(R.string.tab_ranking), modifier)
}
