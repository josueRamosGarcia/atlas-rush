package com.atlasrush.app.daily.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.runtime.LaunchedEffect
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.BackTopBar
import com.atlasrush.app.core.ui.components.ErrorView
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.components.PrimaryButton
import com.atlasrush.app.core.ui.theme.Amber
import com.atlasrush.app.core.ui.theme.CorrectGreen
import com.atlasrush.app.core.ui.theme.WrongRed
import com.atlasrush.app.daily.controller.DailyPhase
import com.atlasrush.app.daily.controller.DailyUiState
import com.atlasrush.app.daily.controller.DailyViewModel
import com.atlasrush.app.game.ui.QuestionContent

@Composable
fun DailyScreen(
    onBack: () -> Unit,
    onRanking: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DailyViewModel = viewModel(factory = DailyViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    val playing = state.phase == DailyPhase.PLAYING

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.pause() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { if (!showExitDialog) viewModel.resume() }

    BackHandler(enabled = playing) {
        showExitDialog = true
        viewModel.pause()
    }

    val haptic = LocalHapticFeedback.current
    val outcome = state.outcome
    LaunchedEffect(outcome) {
        if (outcome != null && !outcome.isCorrect) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val title = stringResource(R.string.home_daily)
    Column(modifier = modifier.fillMaxSize()) {
        if (!playing) BackTopBar(title, onBack)
        when (state.phase) {
            DailyPhase.LOADING -> LoadingView(message = stringResource(R.string.daily_loading))
            DailyPhase.SUBMITTING -> LoadingView(message = stringResource(R.string.daily_submitting))
            DailyPhase.ERROR -> ErrorView(stringResource(R.string.daily_error), viewModel::load)
            DailyPhase.SUBMIT_ERROR -> ErrorView(stringResource(R.string.daily_submit_error), viewModel::retrySubmit)
            DailyPhase.ALREADY_PLAYED -> Message(
                stringResource(R.string.daily_already_played),
                stringResource(R.string.daily_see_ranking),
                onRanking,
            )
            DailyPhase.EXPIRED -> Message(stringResource(R.string.daily_expired), stringResource(R.string.action_home), onBack)
            DailyPhase.DONE -> {
                val result = state.result
                if (result != null) {
                    DailyResult(result.correct, state.totalQuestions, result.points, result.position, onRanking, onBack)
                }
            }
            DailyPhase.PLAYING -> PlayingContent(
                state = state,
                onAnswer = viewModel::answer,
                onClose = {
                    showExitDialog = true
                    viewModel.pause()
                },
            )
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = {
                showExitDialog = false
                viewModel.resume()
            },
            title = { Text(stringResource(R.string.daily_exit_title)) },
            text = { Text(stringResource(R.string.daily_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onBack()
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
private fun Message(text: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(text, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        PrimaryButton(actionLabel, onAction)
    }
}

@Composable
private fun DailyResult(
    correct: Int,
    total: Int,
    points: Int,
    position: Int,
    onRanking: () -> Unit,
    onHome: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.daily_done_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(R.string.result_points, points),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.result_correct, correct, total))
        Text(
            stringResource(R.string.daily_position, position),
            style = MaterialTheme.typography.titleLarge,
            color = Amber,
            fontWeight = FontWeight.Bold,
        )
        PrimaryButton(stringResource(R.string.daily_see_ranking), onRanking)
        OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_home))
        }
    }
}

@Composable
private fun PlayingContent(state: DailyUiState, onAnswer: (String) -> Unit, onClose: () -> Unit) {
    val question = state.question ?: return
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.game_exit))
            }
            Text(
                stringResource(R.string.game_question_number, state.questionNumber, state.totalQuestions),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.weight(1f))
            val streakDescription = stringResource(R.string.game_streak, state.streak)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { contentDescription = streakDescription },
            ) {
                Icon(
                    Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (state.multiplier > 1) Amber else MaterialTheme.colorScheme.outline,
                )
                Text(
                    stringResource(R.string.game_multiplier, state.multiplier),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.game_points, state.points),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }

        val fraction = (state.remainingMs.toFloat() / state.questionMs).coerceIn(0f, 1f)
        val progress by animateFloatAsState(fraction, tween(100, easing = LinearEasing), label = "time")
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
                stringResource(R.string.game_seconds_left, ((state.remainingMs + 999) / 1000).toInt()),
                style = MaterialTheme.typography.titleMedium,
                color = if (urgent) WrongRed else MaterialTheme.colorScheme.onSurface,
            )
        }

        QuestionContent(
            question = question,
            countries = state.countries,
            outcome = state.outcome,
            onSelect = onAnswer,
        )

        val outcome = state.outcome
        if (outcome != null) {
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
}
