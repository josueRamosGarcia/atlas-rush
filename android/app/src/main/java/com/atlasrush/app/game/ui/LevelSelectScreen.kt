package com.atlasrush.app.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.BackTopBar
import com.atlasrush.app.core.ui.components.regionLabel
import com.atlasrush.app.game.controller.LevelItem
import com.atlasrush.app.game.controller.LevelSelectViewModel
import com.atlasrush.app.game.entity.Level

/** Campaña, paso 2: los 6 niveles del modo con estrellas y candados. */
@Composable
fun LevelSelectScreen(
    onPlay: (Level) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LevelSelectViewModel = viewModel(factory = LevelSelectViewModel.Factory),
) {
    val levels by viewModel.levels.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        BackTopBar(stringResource(viewModel.mode.label), onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(levels, key = { it.level.number }) { item ->
                LevelCard(item, onClick = { onPlay(item.level) })
            }
        }
    }
}

@Composable
private fun LevelCard(item: LevelItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = item.unlocked,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.unlocked) 1f else 0.6f),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        item.level.number.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(regionLabel(item.level.region)),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    stringResource(R.string.level_seconds, item.level.secondsPerQuestion),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!item.unlocked) {
                    Text(stringResource(R.string.level_locked), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (item.unlocked) {
                StarsRow(item.stars)
            } else {
                Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.level_locked))
            }
        }
    }
}
