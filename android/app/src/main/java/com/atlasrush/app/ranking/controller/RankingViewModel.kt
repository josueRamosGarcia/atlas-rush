package com.atlasrush.app.ranking.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.profile.repository.ProfileRepository
import com.atlasrush.app.ranking.entity.ActivityDto
import com.atlasrush.app.ranking.entity.RankingDto
import com.atlasrush.app.ranking.entity.RankingTab
import com.atlasrush.app.ranking.repository.RankingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RankingUiState(
    val tab: RankingTab = RankingTab.GLOBAL,
    val mode: GameMode = GameMode.FLAG_TO_COUNTRY,
    val level: Int = 1,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: Boolean = false,
    val ranking: RankingDto? = null,
    val activity: List<ActivityDto>? = null,
    val username: String = "",
)

class RankingViewModel(
    private val rankingRepository: RankingRepository,
    private val gameRepository: GameRepository,
    private val profileRepository: ProfileRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {
    private val _state = MutableStateFlow(RankingUiState())
    val state = _state.asStateFlow()

    private var loadJob: Job? = null
    private var syncJob: Job? = null
    private var loadedOnce = false

    init {
        viewModelScope.launch {
            _state.update { it.copy(username = sessionStore.session.first()?.username.orEmpty()) }
        }
    }

    /**
     * Se llama cada vez que la pantalla de ranking se vuelve visible (por ejemplo, al volver
     * de una partida). La pestaña inferior guarda este ViewModel, así que `init` no se repite:
     * por eso la recarga se hace aquí.
     */
    fun onScreenVisible() {
        val firstTime = !loadedOnce
        loadedOnce = true
        syncAndLoad(showSpinner = firstTime)
    }

    fun selectTab(tab: RankingTab) {
        if (tab == _state.value.tab) return
        _state.update { it.copy(tab = tab) }
        load(showSpinner = true)
    }

    fun selectMode(mode: GameMode) {
        if (mode == _state.value.mode) return
        _state.update { it.copy(mode = mode) }
        load(showSpinner = true)
    }

    fun selectLevel(level: Int) {
        if (level == _state.value.level) return
        _state.update { it.copy(level = level) }
        load(showSpinner = true)
    }

    /** Pull-to-refresh y botón "Reintentar". */
    fun refresh() = syncAndLoad(showSpinner = false)

    /** Primero envía los puntajes pendientes (para que cuenten) y luego descarga el ranking. */
    private fun syncAndLoad(showSpinner: Boolean) {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            gameRepository.syncPending()
            profileRepository.refresh()
            load(showSpinner)
        }
    }

    private fun load(showSpinner: Boolean) {
        loadJob?.cancel()
        _state.update {
            it.copy(loading = showSpinner, refreshing = !showSpinner, error = false, ranking = if (showSpinner) null else it.ranking, activity = if (showSpinner) null else it.activity)
        }
        val current = _state.value
        loadJob = viewModelScope.launch {
            val failed = if (current.tab == RankingTab.ACTIVITY) {
                when (val result = rankingRepository.activity()) {
                    is ApiResult.Success -> {
                        _state.update { it.copy(activity = result.data) }
                        false
                    }
                    is ApiResult.Failure -> true
                }
            } else {
                val result = when (current.tab) {
                    RankingTab.GLOBAL -> rankingRepository.global()
                    RankingTab.LEVEL -> rankingRepository.level(current.mode, current.level)
                    else -> rankingRepository.daily()
                }
                when (result) {
                    is ApiResult.Success -> {
                        _state.update { it.copy(ranking = result.data) }
                        false
                    }
                    is ApiResult.Failure -> true
                }
            }
            _state.update { it.copy(loading = false, refreshing = false, error = failed) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                RankingViewModel(
                    appContainer.rankingRepository,
                    appContainer.gameRepository,
                    appContainer.profileRepository,
                    appContainer.sessionStore,
                )
            }
        }
    }
}
