package com.atlasrush.app.ranking.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.ErrorView
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.components.regionLabel
import com.atlasrush.app.core.ui.theme.Amber
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.ui.label
import com.atlasrush.app.ranking.controller.RankingUiState
import com.atlasrush.app.ranking.controller.RankingViewModel
import com.atlasrush.app.ranking.entity.ActivityDto
import com.atlasrush.app.ranking.entity.MyPositionDto
import com.atlasrush.app.ranking.entity.RankingEntryDto
import com.atlasrush.app.ranking.entity.RankingTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    modifier: Modifier = Modifier,
    viewModel: RankingViewModel = viewModel(factory = RankingViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Recarga cada vez que la pantalla vuelve a verse, así el ranking se actualiza tras una partida.
    LifecycleResumeEffect(Unit) {
        viewModel.onScreenVisible()
        onPauseOrDispose { }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = state.tab.ordinal) {
            RankingTab.entries.forEach { tab ->
                Tab(
                    selected = tab == state.tab,
                    onClick = { viewModel.selectTab(tab) },
                    text = { Text(stringResource(tab.label())) },
                )
            }
        }
        if (state.tab == RankingTab.LEVEL) {
            LevelSelectors(state, viewModel::selectMode, viewModel::selectLevel)
        }

        PullToRefreshBox(
            isRefreshing = state.refreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            val ranking = state.ranking
            when {
                state.loading -> LoadingView()
                state.error -> ErrorView(stringResource(R.string.ranking_error), viewModel::refresh)
                state.tab == RankingTab.ACTIVITY -> ActivityList(state.activity.orEmpty())
                ranking == null -> Box(Modifier.fillMaxSize())
                else -> RankingList(ranking.entries, ranking.me, state.username)
            }
        }
    }
}

private fun RankingTab.label(): Int = when (this) {
    RankingTab.GLOBAL -> R.string.ranking_tab_global
    RankingTab.LEVEL -> R.string.ranking_tab_level
    RankingTab.DAILY -> R.string.ranking_tab_daily
    RankingTab.ACTIVITY -> R.string.ranking_tab_activity
}

@Composable
private fun ActivityList(items: List<ActivityDto>) {
    val english = currentLanguage() == "en"
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (items.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.activity_empty),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                )
            }
        }
        items(items) { item ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(
                    "🎉 " + if (english) item.messageEn else item.message,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun LevelSelectors(
    state: RankingUiState,
    onMode: (GameMode) -> Unit,
    onLevel: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameMode.entries.forEach { mode ->
                FilterChip(
                    selected = mode == state.mode,
                    onClick = { onMode(mode) },
                    label = { Text(stringResource(mode.label)) },
                )
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Level.entries.forEach { level ->
                FilterChip(
                    selected = level.number == state.level,
                    onClick = { onLevel(level.number) },
                    label = { Text("${level.number} · ${stringResource(regionLabel(level.region))}") },
                )
            }
        }
    }
}

@Composable
private fun RankingList(entries: List<RankingEntryDto>, me: MyPositionDto?, username: String) {
    if (entries.isEmpty()) {
        // LazyColumn vacío para que el pull-to-refresh siga funcionando.
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Text(
                    stringResource(R.string.ranking_empty),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                )
            }
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (me != null) item { MyPositionCard(me) }
        items(entries, key = { it.position }) { entry ->
            EntryRow(entry, highlighted = entry.username.equals(username, ignoreCase = true))
        }
    }
}

@Composable
private fun MyPositionCard(me: MyPositionDto) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.ranking_my_position), style = MaterialTheme.typography.labelLarge)
                Text(
                    stringResource(R.string.ranking_position_number, me.position),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                stringResource(R.string.result_points, me.points),
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

@Composable
private fun EntryRow(entry: RankingEntryDto, highlighted: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                medal(entry.position),
                style = MaterialTheme.typography.titleMedium,
                color = if (entry.position <= 3) Amber else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(48.dp),
            )
            Text(
                entry.username,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f),
            )
            Text(stringResource(R.string.result_points, entry.points), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun medal(position: Int): String = when (position) {
    1 -> "🥇"
    2 -> "🥈"
    3 -> "🥉"
    else -> "#$position"
}
