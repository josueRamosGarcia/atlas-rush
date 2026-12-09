package com.atlasrush.app.home.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.auth.service.StartDestination
import com.atlasrush.app.auth.service.StartupDecider
import com.atlasrush.app.core.connectivity.NetworkMonitor
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.countries.repository.CountryRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SplashUiState(
    val wakingServer: Boolean = false,
    val destination: StartDestination? = null,
)

class SplashViewModel(
    private val api: ApiService,
    private val sessionStore: SessionStore,
    private val countryRepository: CountryRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val _state = MutableStateFlow(SplashUiState())
    val state = _state.asStateFlow()

    init {
        start()
    }

    fun start() {
        _state.value = SplashUiState()
        viewModelScope.launch {
            // Sin internet no tiene caso esperar al servidor.
            if (networkMonitor.isOnlineNow()) refreshFromServer()
            // Los puntajes pendientes se enviarán aquí cuando exista el juego (Fase 3).
            val destination = StartupDecider.decide(
                hasSession = sessionStore.currentToken() != null,
                cachedCountries = countryRepository.count(),
            )
            _state.update { it.copy(destination = destination) }
        }
    }

    private suspend fun refreshFromServer() {
        val slowNotice = viewModelScope.launch {
            delay(SLOW_AFTER_MS)
            _state.update { it.copy(wakingServer = true) }
        }
        if (safeApiCall { api.health() } is ApiResult.Success) countryRepository.sync()
        slowNotice.cancel()
    }

    companion object {
        private const val SLOW_AFTER_MS = 3_000L

        val Factory = viewModelFactory {
            initializer {
                SplashViewModel(
                    appContainer.api,
                    appContainer.sessionStore,
                    appContainer.countryRepository,
                    appContainer.networkMonitor,
                )
            }
        }
    }
}
