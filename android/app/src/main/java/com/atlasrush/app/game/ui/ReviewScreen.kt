package com.atlasrush.app.game.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.BackTopBar
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.components.PrimaryButton
import com.atlasrush.app.core.ui.theme.CorrectGreen
import com.atlasrush.app.core.ui.theme.WrongRed
import com.atlasrush.app.game.controller.ReviewViewModel

/** Repasar errores: mismo componente de pregunta, sin vidas ni tiempo. */
@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = viewModel(factory = ReviewViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        BackTopBar(stringResource(R.string.review_title), onBack)
        val question = state.question
        when {
            state.loading -> LoadingView()
            state.isEmpty -> Message(stringResource(R.string.review_empty))
            state.finished -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                Text(stringResource(R.string.review_finished), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.review_score, state.correct, state.questions.size),
                    style = MaterialTheme.typography.titleLarge,
                )
                PrimaryButton(stringResource(R.string.review_again), viewModel::start)
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_home))
                }
            }
            question != null -> Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    stringResource(R.string.game_question_number, state.index + 1, state.questions.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(R.string.review_rule), style = MaterialTheme.typography.bodySmall)
                QuestionContent(question, state.countries, state.outcome, viewModel::answer)
                state.outcome?.let { outcome ->
                    Text(
                        stringResource(if (outcome.isCorrect) R.string.game_correct else R.string.game_wrong),
                        style = MaterialTheme.typography.titleLarge,
                        color = if (outcome.isCorrect) CorrectGreen else WrongRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
    )
}
