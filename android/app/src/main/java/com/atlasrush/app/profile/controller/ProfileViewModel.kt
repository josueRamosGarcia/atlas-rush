package com.atlasrush.app.profile.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.auth.repository.AuthRepository
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.profile.entity.PlayerTitle
import com.atlasrush.app.profile.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val username: String = "",
    val totalPoints: Int = 0,
    val title: PlayerTitle = PlayerTitle.TOURIST,
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    val state = profileRepository.session
        .map { session ->
            val points = session?.totalPoints ?: 0
            ProfileUiState(session?.username.orEmpty(), points, PlayerTitle.fromPoints(points))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    init {
        viewModelScope.launch { profileRepository.refresh() }
    }

    /** Al borrar la sesión, la navegación regresa sola a Login. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ProfileViewModel(appContainer.profileRepository, appContainer.authRepository)
            }
        }
    }
}
