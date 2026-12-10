package com.atlasrush.app.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.ErrorView
import com.atlasrush.app.core.ui.components.FlagImage
import com.atlasrush.app.core.ui.components.PrimaryButton
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.theme.Amber
import com.atlasrush.app.core.ui.theme.WrongRed
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.displayCapital
import com.atlasrush.app.countries.entity.displayName
import com.atlasrush.app.game.controller.ResultViewModel
import com.atlasrush.app.game.entity.GameResult
import com.atlasrush.app.game.repository.ScoreSubmission
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    onRetry: (GameResult) -> Unit,
    onNextLevel: (GameResult) -> Unit,
    onHome: () -> Unit,
    onLearnMore: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultViewModel = viewModel(factory = ResultViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.result
    if (result == null) {
        // Pasa si Android cerró la app en segundo plano: el resultado vivía en memoria.
        ErrorView(stringResource(R.string.result_unavailable), onHome, modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(if (result.gameOver) R.string.result_game_over else R.string.result_completed),
            style = MaterialTheme.typography.headlineMedium,
            color = if (result.gameOver) WrongRed else MaterialTheme.colorScheme.primary,
        )
        AnimatedStars(result.stars)
        if (state.newRecord) {
            Text(
                stringResource(R.string.result_new_record),
                style = MaterialTheme.typography.titleLarge,
                color = Amber,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            stringResource(R.string.result_points, result.points),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.result_correct, result.correct, result.total))
        Text(stringResource(R.string.result_best_combo, result.maxCombo))
        SubmissionStatus(state.submission)

        if (state.canGoNext) PrimaryButton(stringResource(R.string.result_next_level), { onNextLevel(result) })
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { onRetry(result) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.result_retry))
            }
            OutlinedButton(onClick = onHome, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_home))
            }
        }

        if (state.missedCountries.isNotEmpty()) {
            Text(
                stringResource(R.string.result_missed_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            )
            val language = currentLanguage()
            state.missedCountries.forEach { country ->
                MissedCountry(country, language, onLearnMore = { onLearnMore(country.code) })
            }
        }
    }
}

/** Las estrellas aparecen una por una con un pequeño rebote. */
@Composable
private fun AnimatedStars(stars: Int) {
    val scales = remember { List(3) { Animatable(0f) } }
    LaunchedEffect(stars) {
        scales.forEach { scale ->
            delay(250)
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    val description = stringResource(R.string.result_stars, stars)
    Row(modifier = Modifier.semantics { contentDescription = description }) {
        scales.forEachIndexed { index, scale ->
            Icon(
                if (index < stars) Icons.Filled.Star else Icons.Filled.StarOutline,
                contentDescription = null,
                tint = Amber,
                modifier = Modifier
                    .size(64.dp)
                    .scale(scale.value),
            )
        }
    }
}

@Composable
private fun SubmissionStatus(submission: ScoreSubmission?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (submission == null) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
        Text(
            stringResource(
                when (submission) {
                    null -> R.string.result_sending
                    is ScoreSubmission.Sent -> R.string.result_sent
                    ScoreSubmission.Queued -> R.string.result_queued
                    ScoreSubmission.Rejected -> R.string.result_rejected
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun MissedCountry(country: CountryEntity, language: String, onLearnMore: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlagImage(country.code, contentDescription = null, modifier = Modifier.width(48.dp).height(32.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(country.displayName(language), style = MaterialTheme.typography.titleMedium)
                Text(country.displayCapital(language), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onLearnMore) { Text(stringResource(R.string.result_learn_more)) }
        }
    }
}
