package com.atlasrush.app.profile.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.auth.repository.AuthRepository
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.profile.entity.HistoryItem
import com.atlasrush.app.profile.entity.PlayerDto
import com.atlasrush.app.profile.entity.PlayerTitle
import com.atlasrush.app.profile.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val username: String = "",
    val totalPoints: Int = 0,
    val title: PlayerTitle = PlayerTitle.TOURIST,
    /** Estadísticas del servidor (la última copia guardada si no hay internet); null si nunca se bajaron. */
    val stats: PlayerDto? = null,
    /** Mejores estrellas: modo → (nivel → estrellas). */
    val progress: Map<GameMode, Map<Int, Int>> = emptyMap(),
    val history: List<HistoryItem> = emptyList(),
    val historyLoading: Boolean = true,
    /** Códigos de logros desbloqueados; null si no se pudieron cargar. */
    val achievements: Set<String>? = null,
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val history = MutableStateFlow<List<HistoryItem>?>(null)
    private val achievements = MutableStateFlow<Set<String>?>(null)

    val state = combine(
        profileRepository.session,
        profileRepository.cachedStats,
        gameRepository.progress,
        history,
        achievements,
    ) { session, stats, progress, history, achievements ->
        val points = session?.totalPoints ?: 0
        ProfileUiState(
            username = session?.username.orEmpty(),
            totalPoints = points,
            title = PlayerTitle.fromPoints(points),
            stats = stats,
            progress = progress,
            history = history.orEmpty(),
            historyLoading = history == null,
            achievements = achievements,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    init {
        refresh()
    }

    /** Envía puntajes pendientes y vuelve a pedir perfil, progreso e historial. */
    fun refresh() {
        viewModelScope.launch {
            gameRepository.syncPending()
            profileRepository.refresh()
            gameRepository.syncProgress()
            history.update { profileRepository.history() }
            profileRepository.achievements()?.let { codes -> achievements.update { codes } }
        }
    }

    /** Al borrar la sesión, la navegación regresa sola a Login. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ProfileViewModel(
                    appContainer.profileRepository,
                    appContainer.gameRepository,
                    appContainer.authRepository,
                )
            }
        }
    }
}
