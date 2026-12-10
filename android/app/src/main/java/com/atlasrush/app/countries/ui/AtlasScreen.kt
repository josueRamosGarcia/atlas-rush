package com.atlasrush.app.countries.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.FlagImage
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.components.REGIONS
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.components.regionLabel
import com.atlasrush.app.countries.controller.AtlasViewModel
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.displayCapital
import com.atlasrush.app.countries.entity.displayName
import java.text.Collator
import java.util.Locale

/** Atlas: buscador, filtro por región y lista de países (funciona sin internet). */
@Composable
fun AtlasScreen(
    onOpenCountry: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AtlasViewModel = viewModel(factory = AtlasViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = currentLanguage()
    // Orden alfabético que respeta acentos (É junto a E).
    val countries = remember(state.countries, language) {
        val collator = Collator.getInstance(Locale.forLanguageTag(language))
        state.countries.sortedWith(compareBy(collator) { it.displayName(language) })
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = { Text(stringResource(R.string.atlas_search)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = state.region == null,
                    onClick = { viewModel.onRegionChange(null) },
                    label = { Text(stringResource(R.string.region_all)) },
                )
            }
            items(REGIONS) { region ->
                FilterChip(
                    selected = state.region == region,
                    onClick = { viewModel.onRegionChange(region) },
                    label = { Text(stringResource(regionLabel(region))) },
                )
            }
        }
        when {
            state.loading -> LoadingView()
            countries.isEmpty() -> Text(
                stringResource(R.string.atlas_empty),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
            )
            else -> LazyColumn {
                items(countries, key = { it.code }) { country ->
                    CountryRow(country, language, onClick = { onOpenCountry(country.code) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun CountryRow(country: CountryEntity, language: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FlagImage(country.code, contentDescription = null, modifier = Modifier.width(48.dp).height(32.dp))
        Column {
            Text(country.displayName(language), style = MaterialTheme.typography.titleMedium)
            Text(country.displayCapital(language), style = MaterialTheme.typography.bodySmall)
        }
    }
}
