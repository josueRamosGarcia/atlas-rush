package com.atlasrush.app.home.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.connectivity.NetworkMonitor
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.countries.repository.CountryRepository
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.MistakeRepository
import com.atlasrush.app.profile.entity.PlayerTitle
import com.atlasrush.app.profile.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val username: String = "",
    val title: PlayerTitle = PlayerTitle.TOURIST,
    val cachedCountries: Int = 0,
    val mistakes: Int = 0,
    val offline: Boolean = false,
)

class HomeViewModel(
    private val profileRepository: ProfileRepository,
    private val countryRepository: CountryRepository,
    mistakeRepository: MistakeRepository,
    private val gameRepository: GameRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    val state = combine(
        profileRepository.session,
        countryRepository.cachedCount,
        mistakeRepository.count,
        networkMonitor.isOnline,
    ) { session, countries, mistakes, online ->
        HomeUiState(
            username = session?.username.orEmpty(),
            title = PlayerTitle.fromPoints(session?.totalPoints ?: 0),
            cachedCountries = countries,
            mistakes = mistakes,
            offline = !online,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        // Al entrar y cada vez que vuelve el internet se actualizan los datos.
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online) {
                    profileRepository.refresh()
                    if (countryRepository.count() == 0) countryRepository.sync()
                    // Puntajes jugados sin internet.
                    gameRepository.syncPending()
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    appContainer.profileRepository,
                    appContainer.countryRepository,
                    appContainer.mistakeRepository,
                    appContainer.gameRepository,
                    appContainer.networkMonitor,
                )
            }
        }
    }
}
