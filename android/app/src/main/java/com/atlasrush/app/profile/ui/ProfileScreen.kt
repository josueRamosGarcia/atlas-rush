package com.atlasrush.app.profile.ui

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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.components.regionLabel
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.ui.StarsRow
import com.atlasrush.app.game.ui.label
import com.atlasrush.app.profile.controller.ProfileUiState
import com.atlasrush.app.profile.controller.ProfileViewModel
import com.atlasrush.app.profile.entity.AchievementType
import com.atlasrush.app.profile.entity.HistoryItem
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cada vez que vuelves a esta pestaña se actualizan perfil, historial y logros.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Header(state)
        Stats(state)
        Progress(state)
        Achievements(state)
        History(state)
        LanguageSelector()
        OutlinedButton(onClick = viewModel::logout, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_logout))
        }
    }
}

@Composable
private fun Header(state: ProfileUiState) {
    Icon(
        Icons.Filled.AccountCircle,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(80.dp),
    )
    Text(state.username, style = MaterialTheme.typography.headlineMedium)
    Text(
        stringResource(state.title.label),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
    Text(pluralStringResource(R.plurals.profile_points, state.totalPoints, state.totalPoints))

    // Barra hacia el siguiente título.
    val next = state.title.next
    if (next == null) {
        Text(stringResource(R.string.profile_max_title), style = MaterialTheme.typography.bodyMedium)
    } else {
        LinearProgressIndicator(
            progress = { state.title.progress(state.totalPoints) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.profile_next_title, next.minPoints - state.totalPoints, stringResource(next.label)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Stats(state: ProfileUiState) {
    val stats = state.stats ?: return
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatItem(stats.gamesPlayed.toString(), stringResource(R.string.profile_stat_games))
            StatItem("${stats.accuracy.roundToInt()}%", stringResource(R.string.profile_stat_accuracy))
            StatItem(stats.bestCombo.toString(), stringResource(R.string.profile_stat_combo))
        }
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/** Estrellas ganadas en cada modo (máximo 6 niveles × 3 estrellas). */
@Composable
private fun Progress(state: ProfileUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.profile_progress_title), style = MaterialTheme.typography.titleMedium)
            GameMode.entries.forEach { mode ->
                val stars = state.progress[mode].orEmpty()
                val total = stars.values.sum()
                val max = Level.entries.size * 3
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row {
                        Text(stringResource(mode.label), modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.profile_progress_stars, total, max), fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { total.toFloat() / max },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** Cambia el idioma de toda la app; Android vuelve a crear la pantalla con los textos nuevos. */
@Composable
private fun LanguageSelector() {
    val current = currentLanguage()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.profile_language_title), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("es" to R.string.language_spanish, "en" to R.string.language_english).forEach { (tag, label) ->
                    FilterChip(
                        selected = current == tag,
                        onClick = {
                            if (current != tag) {
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                            }
                        },
                        label = { Text(stringResource(label)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Achievements(state: ProfileUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val unlocked = state.achievements
            Text(
                stringResource(R.string.profile_achievements_title) +
                    if (unlocked != null) " (${unlocked.size}/${AchievementType.entries.size})" else "",
                style = MaterialTheme.typography.titleMedium,
            )
            if (unlocked == null) Text(stringResource(R.string.profile_achievements_offline))
            AchievementType.entries.forEach { type ->
                val done = unlocked?.contains(type.code) == true
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (done) "🏆" else "🔒", style = MaterialTheme.typography.titleLarge)
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(type.title),
                            fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
                            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(stringResource(type.description), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun History(state: ProfileUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.profile_history_title), style = MaterialTheme.typography.titleMedium)
            when {
                state.historyLoading -> Text(stringResource(R.string.profile_history_loading))
                state.history.isEmpty() -> Text(stringResource(R.string.profile_history_empty))
                else -> state.history.take(HISTORY_SHOWN).forEach { HistoryRow(it) }
            }
        }
    }
}

@Composable
private fun HistoryRow(item: HistoryItem) {
    val mode = GameMode.entries.find { it.name == item.mode }
    val level = Level.entries.find { it.number == item.level }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(mode?.let { stringResource(it.label) }.orEmpty(), style = MaterialTheme.typography.bodyLarge)
            Text(
                listOfNotNull(
                    level?.let { stringResource(R.string.level_number, it.number) + " " + stringResource(regionLabel(it.region)) },
                    stringResource(R.string.result_correct, item.correct, item.total),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(stringResource(R.string.result_points, item.points), fontWeight = FontWeight.Bold)
            StarsRow(item.stars, size = 16.dp)
        }
    }
}

private const val HISTORY_SHOWN = 10
