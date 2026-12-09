package com.atlasrush.app.countries.controller

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.CountryInfo
import com.atlasrush.app.countries.repository.CountryRepository
import com.atlasrush.app.countries.service.CountryInfoService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la parte de Wikipedia. */
sealed interface WikiState {
    data object Loading : WikiState
    data class Loaded(val info: CountryInfo) : WikiState
    data object Missing : WikiState
    data object Offline : WikiState
}

data class CountryDetailUiState(
    val loading: Boolean = true,
    val country: CountryEntity? = null,
    val wiki: WikiState = WikiState.Loading,
)

class CountryDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val countryRepository: CountryRepository,
    private val countryInfoService: CountryInfoService,
) : ViewModel() {
    private val code: String = checkNotNull(savedStateHandle[ARG_CODE])

    private val _state = MutableStateFlow(CountryDetailUiState())
    val state = _state.asStateFlow()

    private var language: String? = null
    private var wikiJob: Job? = null

    /** La pantalla lo llama con el idioma actual (y otra vez si el idioma cambia). */
    fun load(language: String) {
        if (language == this.language) return
        this.language = language
        retry()
    }

    fun retry() {
        val language = language ?: return
        wikiJob?.cancel()
        wikiJob = viewModelScope.launch {
            val country = _state.value.country ?: countryRepository.find(code)
            _state.update { it.copy(loading = false, country = country, wiki = WikiState.Loading) }
            if (country == null) return@launch
            val wiki = when (val result = countryInfoService.fetch(country, language)) {
                is ApiResult.Success -> result.data?.let { WikiState.Loaded(it) } ?: WikiState.Missing
                is ApiResult.Failure -> WikiState.Offline
            }
            _state.update { it.copy(wiki = wiki) }
        }
    }

    companion object {
        const val ARG_CODE = "code"

        val Factory = viewModelFactory {
            initializer {
                CountryDetailViewModel(
                    createSavedStateHandle(),
                    appContainer.countryRepository,
                    appContainer.countryInfoService,
                )
            }
        }
    }
}
