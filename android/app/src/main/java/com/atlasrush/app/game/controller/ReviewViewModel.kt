package com.atlasrush.app.game.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.entity.QuestionType
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.MistakeRepository
import com.atlasrush.app.game.service.QuestionGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val loading: Boolean = true,
    val questions: List<Question> = emptyList(),
    val index: Int = 0,
    val countries: Map<String, CountryEntity> = emptyMap(),
    val outcome: AnswerOutcome? = null,
    val correct: Int = 0,
    val finished: Boolean = false,
) {
    val question: Question? get() = questions.getOrNull(index)
    val isEmpty: Boolean get() = !loading && questions.isEmpty()
}

/** Repaso de errores: sin vidas, sin tiempo y sin puntos para el ranking. */
class ReviewViewModel(
    private val mistakeRepository: MistakeRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ReviewUiState())
    val state = _state.asStateFlow()

    init {
        start()
    }

    /** Arma una ronda con hasta 10 errores guardados. */
    fun start() {
        _state.value = ReviewUiState()
        viewModelScope.launch {
            val countries = gameRepository.countries().associateBy { it.code }
            val generator = QuestionGenerator(countries.values.toList())
            val questions = mistakeRepository.all()
                .shuffled()
                .take(ROUND_SIZE)
                .mapNotNull { mistake ->
                    val country = countries[mistake.countryCode] ?: return@mapNotNull null
                    val type = QuestionType.entries.find { it.name == mistake.type } ?: return@mapNotNull null
                    generator.questionFor(country, type)
                }
            _state.update { it.copy(loading = false, questions = questions, countries = countries) }
        }
    }

    fun answer(code: String) {
        val current = _state.value
        val question = current.question ?: return
        if (current.outcome != null) return
        val isCorrect = code == question.answerCode
        _state.update {
            it.copy(
                outcome = AnswerOutcome(code, question.answerCode, isCorrect, pointsEarned = 0),
                correct = it.correct + if (isCorrect) 1 else 0,
            )
        }
        viewModelScope.launch {
            if (isCorrect) {
                mistakeRepository.recordReviewCorrect(question.answerCode, question.type)
            } else {
                mistakeRepository.recordWrong(question.answerCode, question.type)
            }
            delay(GameViewModel.FEEDBACK_MS)
            _state.update {
                val next = it.index + 1
                if (next >= it.questions.size) it.copy(finished = true)
                else it.copy(index = next, outcome = null)
            }
        }
    }

    companion object {
        private const val ROUND_SIZE = 10

        val Factory = viewModelFactory {
            initializer { ReviewViewModel(appContainer.mistakeRepository, appContainer.gameRepository) }
        }
    }
}
