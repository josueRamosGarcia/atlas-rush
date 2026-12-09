package com.atlasrush.app.game.controller

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.service.ScoreCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LevelItem(val level: Level, val stars: Int, val unlocked: Boolean)

class LevelSelectViewModel(
    savedStateHandle: SavedStateHandle,
    private val gameRepository: GameRepository,
) : ViewModel() {
    val mode: GameMode = GameMode.valueOf(checkNotNull(savedStateHandle[ARG_MODE]))

    val levels = gameRepository.progress
        .map { progress ->
            val stars = progress[mode].orEmpty()
            Level.entries.map { LevelItem(it, stars[it.number] ?: 0, ScoreCalculator.isUnlocked(it, stars)) }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            Level.entries.map { LevelItem(it, 0, it.number == 1) },
        )

    init {
        // Trae estrellas ganadas en otro celular; si no hay red se queda con lo local.
        viewModelScope.launch { gameRepository.syncProgress() }
    }

    companion object {
        const val ARG_MODE = "mode"

        val Factory = viewModelFactory {
            initializer { LevelSelectViewModel(createSavedStateHandle(), appContainer.gameRepository) }
        }
    }
}
