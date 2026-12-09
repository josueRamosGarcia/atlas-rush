package com.atlasrush.app.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.ErrorView
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.theme.Amber
import com.atlasrush.app.core.ui.theme.CorrectGreen
import com.atlasrush.app.core.ui.theme.WrongRed
import com.atlasrush.app.game.controller.GameUiState
import com.atlasrush.app.game.controller.GameViewModel
import com.atlasrush.app.game.entity.GameState
import com.atlasrush.app.game.service.ScoreCalculator

@Composable
fun GameScreen(
    onFinished: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = viewModel(factory = GameViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showExitDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.finished) { if (state.finished) onFinished() }

    // El reloj se detiene si la app pasa a segundo plano o mientras se decide si salir.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.pause() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { if (!showExitDialog) viewModel.resume() }

    BackHandler(enabled = !state.finished) {
        showExitDialog = true
        viewModel.pause()
    }

    // Vibración corta al fallar.
    val haptic = LocalHapticFeedback.current
    val outcome = state.game?.lastOutcome
    LaunchedEffect(outcome) {
        if (outcome != null && !outcome.isCorrect) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val game = state.game
    when {
        state.noCountries -> ErrorView(stringResource(R.string.game_not_enough_countries), onExit, modifier)
        state.loading || game == null -> LoadingView(modifier)
        else -> GameContent(
            state = state,
            game = game,
            onAnswer = viewModel::answer,
            onFiftyFifty = viewModel::useFiftyFifty,
            onExtraTime = viewModel::useExtraTime,
            onSkip = viewModel::skip,
            onClose = {
                showExitDialog = true
                viewModel.pause()
            },
            modifier = modifier,
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = {
                showExitDialog = false
                viewModel.resume()
            },
            title = { Text(stringResource(R.string.game_exit_title)) },
            text = { Text(stringResource(R.string.game_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onExit()
                }) { Text(stringResource(R.string.game_exit_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    viewModel.resume()
                }) { Text(stringResource(R.string.game_exit_cancel)) }
            },
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    game: GameState,
    onAnswer: (String) -> Unit,
    onFiftyFifty: () -> Unit,
    onExtraTime: () -> Unit,
    onSkip: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusBar(game, onClose)
        TimeBar(state)

        QuestionContent(
            question = game.question,
            countries = state.countries,
            outcome = game.lastOutcome,
            removedOptions = game.removedOptions,
            onSelect = onAnswer,
        )

        Feedback(game)

        val canUse = game.lastOutcome == null
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Lifeline(Icons.Filled.Percent, stringResource(R.string.lifeline_fifty_fifty), canUse && !game.fiftyFiftyUsed, onFiftyFifty, Modifier.weight(1f))
            Lifeline(Icons.Filled.MoreTime, stringResource(R.string.lifeline_extra_time), canUse && !game.extraTimeUsed, onExtraTime, Modifier.weight(1f))
            Lifeline(Icons.Filled.SkipNext, stringResource(R.string.lifeline_skip), canUse && !game.skipUsed, onSkip, Modifier.weight(1f))
        }
    }
}

/** Vidas, número de pregunta, racha/multiplicador y puntos. */
@Composable
private fun StatusBar(game: GameState, onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.game_exit))
        }
        val livesDescription = stringResource(R.string.game_lives, game.lives)
        Row(modifier = Modifier.semantics { contentDescription = livesDescription }) {
            repeat(ScoreCalculator.LIVES) { index ->
                Icon(
                    if (index < game.lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = WrongRed,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            stringResource(R.string.game_question_number, game.questionNumber, game.totalQuestions),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.weight(1f))
        val streakDescription = stringResource(R.string.game_streak, game.streak)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics { contentDescription = streakDescription },
        ) {
            Icon(
                Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = if (game.multiplier > 1) Amber else MaterialTheme.colorScheme.outline,
            )
            Text(
                stringResource(R.string.game_multiplier, game.multiplier),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            stringResource(R.string.game_points, game.points),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Barra de tiempo animada: cambia a rojo en los últimos 3 segundos. */
@Composable
private fun TimeBar(state: GameUiState) {
    val fraction = (state.remainingMs.toFloat() / state.questionMs).coerceIn(0f, 1f)
    val progress by animateFloatAsState(fraction, tween(100, easing = LinearEasing), label = "time")
    val seconds = ((state.remainingMs + 999) / 1000).toInt()
    val urgent = state.remainingMs <= 3_000
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LinearProgressIndicator(
            progress = { progress },
            color = if (urgent) WrongRed else MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .height(10.dp),
        )
        Text(
            stringResource(R.string.game_seconds_left, seconds),
            style = MaterialTheme.typography.titleMedium,
            color = if (urgent) WrongRed else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun Feedback(game: GameState) {
    val outcome = game.lastOutcome
    AnimatedVisibility(visible = outcome != null) {
        if (outcome == null) return@AnimatedVisibility
        val text = when {
            outcome.isCorrect -> stringResource(R.string.game_correct) + "  " +
                stringResource(R.string.game_points_earned, outcome.pointsEarned)
            outcome.selectedCode == null -> stringResource(R.string.game_timeout)
            else -> stringResource(R.string.game_wrong)
        }
        Text(
            text,
            style = MaterialTheme.typography.titleLarge,
            color = if (outcome.isCorrect) CorrectGreen else WrongRed,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Lifeline(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, maxLines = 1)
    }
}
