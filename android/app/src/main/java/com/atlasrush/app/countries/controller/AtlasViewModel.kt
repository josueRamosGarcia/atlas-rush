package com.atlasrush.app.countries.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.repository.CountryRepository
import com.atlasrush.app.countries.service.CountrySearch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AtlasUiState(
    val query: String = "",
    /** null = todas las regiones. */
    val region: String? = null,
    val countries: List<CountryEntity> = emptyList(),
    val loading: Boolean = true,
)

/** Lista de países guardados con buscador y filtro por región (funciona sin internet). */
class AtlasViewModel(countryRepository: CountryRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val region = MutableStateFlow<String?>(null)

    val state = combine(countryRepository.all, query, region) { countries, query, region ->
        AtlasUiState(query, region, CountrySearch.filter(countries, query, region), loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AtlasUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onRegionChange(value: String?) {
        region.value = value
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { AtlasViewModel(appContainer.countryRepository) }
        }
    }
}
