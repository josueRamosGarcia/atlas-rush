package com.atlasrush.app.game.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.repository.CountryRepository
import com.atlasrush.app.game.entity.GameResult
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.LastGameStore
import com.atlasrush.app.game.repository.ScoreSubmission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResultUiState(
    val result: GameResult? = null,
    val newRecord: Boolean = false,
    /** null mientras se envía. */
    val submission: ScoreSubmission? = null,
    val missedCountries: List<CountryEntity> = emptyList(),
) {
    /** Hay siguiente nivel y ya quedó desbloqueado (≥1★). */
    val canGoNext: Boolean
        get() = result != null && result.stars >= 1 && result.level != Level.entries.last()
}

/** Muestra el resultado y lo guarda: Room + API (o cola offline si no hay red). */
class ResultViewModel(
    lastGameStore: LastGameStore,
    private val gameRepository: GameRepository,
    private val countryRepository: CountryRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ResultUiState(result = lastGameStore.take()))
    val state = _state.asStateFlow()

    init {
        _state.value.result?.let { result ->
            viewModelScope.launch {
                // El récord se compara ANTES de guardar esta partida.
                val previous = gameRepository.previousBest(result.mode, result.level)
                val missed = result.missed.map { it.answerCode }.distinct().mapNotNull { countryRepository.find(it) }
                _state.update {
                    it.copy(
                        newRecord = result.points > 0 && (previous == null || result.points > previous),
                        missedCountries = missed,
                    )
                }
                val submission = gameRepository.saveGame(result)
                _state.update { it.copy(submission = submission) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ResultViewModel(appContainer.lastGameStore, appContainer.gameRepository, appContainer.countryRepository)
            }
        }
    }
}
