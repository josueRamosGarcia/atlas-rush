package com.atlasrush.app.game.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.FlagImage
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.theme.CorrectGreen
import com.atlasrush.app.core.ui.theme.WrongRed
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.displayName
import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.entity.QuestionType

private val FLAG_HEIGHT = 170.dp
private val OPTION_FLAG_HEIGHT = 80.dp

/**
 * Enunciado + 4 opciones. Se usa en la partida y en el repaso.
 * Con [outcome] pinta la correcta en verde y la elegida (si falló) en rojo.
 */
@Composable
fun QuestionContent(
    question: Question,
    countries: Map<String, CountryEntity>,
    outcome: AnswerOutcome?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    removedOptions: Set<String> = emptySet(),
) {
    val language = currentLanguage()
    val answer = countries[question.answerCode]
    val answerName = answer?.displayName(language).orEmpty()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        when (question.type) {
            QuestionType.FLAG_TO_COUNTRY -> {
                Text(
                    stringResource(R.string.game_prompt_flag),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                // Caja de tamaño fijo: así las banderas altas o cuadradas (Nepal, Suiza) no cambian el diseño.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FLAG_HEIGHT),
                    contentAlignment = Alignment.Center,
                ) {
                    FlagImage(
                        question.answerCode,
                        contentDescription = stringResource(R.string.game_flag_description),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            QuestionType.COUNTRY_TO_CAPITAL -> Prompt(stringResource(R.string.game_prompt_capital, answerName))
            QuestionType.COUNTRY_TO_FLAG -> Prompt(stringResource(R.string.game_prompt_country_flag, answerName))
        }

        val options = question.options
        if (question.type == QuestionType.COUNTRY_TO_FLAG) {
            // Cuadrícula 2×2 de banderas.
            options.chunked(2).forEachIndexed { row, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEachIndexed { column, code ->
                        val number = row * 2 + column + 1
                        OptionCard(code, outcome, code in removedOptions, onSelect, Modifier.weight(1f)) {
                            FlagImage(
                                code,
                                contentDescription = stringResource(R.string.game_option_description, number),
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth()
                                    .height(OPTION_FLAG_HEIGHT),
                            )
                        }
                    }
                }
            }
        } else {
            options.forEach { code ->
                val country = countries[code]
                val text = when (question.type) {
                    QuestionType.COUNTRY_TO_CAPITAL -> country?.capital
                    else -> country?.displayName(language)
                }.orEmpty()
                OptionCard(code, outcome, code in removedOptions, onSelect, Modifier.fillMaxWidth()) {
                    Text(
                        text,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Prompt(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OptionCard(
    code: String,
    outcome: AnswerOutcome?,
    removed: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val target = when {
        outcome == null -> MaterialTheme.colorScheme.surfaceVariant
        code == outcome.correctCode -> CorrectGreen
        code == outcome.selectedCode -> WrongRed
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val color by animateColorAsState(target, label = "option")
    val highlighted = target == CorrectGreen || target == WrongRed
    Card(
        onClick = { onSelect(code) },
        enabled = outcome == null && !removed,
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            disabledContainerColor = color,
            disabledContentColor = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.alpha(if (removed) 0.25f else 1f),
    ) {
        content()
    }
}
