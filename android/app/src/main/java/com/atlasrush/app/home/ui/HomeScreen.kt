package com.atlasrush.app.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.OfflineBanner
import com.atlasrush.app.daily.entity.DailyStatus
import com.atlasrush.app.home.controller.HomeViewModel

@Composable
fun HomeScreen(
    onCampaign: () -> Unit,
    onDaily: () -> Unit,
    onReview: () -> Unit,
    onAtlas: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refreshDaily() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.home_greeting, state.username),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            stringResource(state.title.label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        if (state.offline) OfflineBanner()

        HomeCard(
            Icons.Filled.Flag,
            stringResource(R.string.home_campaign),
            stringResource(R.string.home_campaign_description),
            onCampaign,
        )
        HomeCard(
            Icons.Filled.Event,
            stringResource(R.string.home_daily),
            stringResource(
                when (state.daily) {
                    DailyStatus.PLAYED -> R.string.home_daily_played
                    DailyStatus.OFFLINE -> R.string.home_daily_offline
                    DailyStatus.AVAILABLE -> R.string.home_daily_available
                    DailyStatus.UNKNOWN -> R.string.home_daily_description
                },
            ),
            onDaily,
        )
        HomeCard(
            Icons.Filled.Replay,
            stringResource(R.string.home_review),
            stringResource(R.string.home_review_description),
            onReview,
            badge = state.mistakes,
        )
        HomeCard(
            Icons.Filled.Public,
            stringResource(R.string.home_atlas),
            stringResource(R.string.home_atlas_description),
            onAtlas,
        )

        Text(
            pluralStringResource(
                R.plurals.home_cached_countries,
                state.cachedCountries,
                state.cachedCountries,
            ),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun HomeCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    badge: Int = 0,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(description, style = MaterialTheme.typography.bodyMedium)
            }
            if (badge > 0) Badge { Text(badge.toString()) }
        }
    }
}
