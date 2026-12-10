package com.atlasrush.app.countries.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.BackTopBar
import com.atlasrush.app.core.ui.components.FlagImage
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.components.regionLabel
import com.atlasrush.app.core.ui.components.subregionLabel
import com.atlasrush.app.countries.controller.CountryDetailViewModel
import com.atlasrush.app.countries.controller.WikiState
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.displayCapital
import com.atlasrush.app.countries.entity.displayName
import java.text.NumberFormat
import java.util.Locale

/** Ficha del país: datos guardados + mapa + resumen e imagen de Wikipedia. */
@Composable
fun CountryDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CountryDetailViewModel = viewModel(factory = CountryDetailViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = currentLanguage()
    LaunchedEffect(language) { viewModel.load(language) }

    val country = state.country
    Column(modifier = modifier.fillMaxSize()) {
        BackTopBar(country?.displayName(language).orEmpty(), onBack)
        when {
            state.loading -> LoadingView()
            country == null -> Text(stringResource(R.string.country_not_found), modifier = Modifier.padding(24.dp))
            else -> Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FlagImage(
                    country.code,
                    contentDescription = stringResource(R.string.country_flag_description, country.displayName(language)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .aspectRatio(1.6f),
                )
                Facts(country, language)
                HorizontalDivider()
                Text(stringResource(R.string.country_map_title), style = MaterialTheme.typography.titleLarge)
                CountryMapSection(country, language)
                HorizontalDivider()
                Text(stringResource(R.string.country_wikipedia_title), style = MaterialTheme.typography.titleLarge)
                WikiSection(state.wiki, country.displayName(language), viewModel::retry)
            }
        }
    }
}

@Composable
private fun Facts(country: CountryEntity, language: String) {
    val area = NumberFormat.getIntegerInstance(Locale.forLanguageTag(language)).format(country.area)
    Fact(stringResource(R.string.country_capital), country.displayCapital(language))
    Fact(stringResource(R.string.country_region), stringResource(regionLabel(country.region)))
    val subregion = subregionLabel(country.subregion)?.let { stringResource(it) } ?: country.subregion
    Fact(stringResource(R.string.country_subregion), subregion)
    Fact(stringResource(R.string.country_area), stringResource(R.string.country_area_value, area))
}

@Composable
private fun Fact(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(2f))
    }
}

@Composable
private fun WikiSection(wiki: WikiState, countryName: String, onRetry: () -> Unit) {
    when (wiki) {
        WikiState.Loading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        WikiState.Missing -> Text(stringResource(R.string.country_wikipedia_missing))
        WikiState.Offline -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.country_wikipedia_offline))
            OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
        is WikiState.Loaded -> Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            wiki.info.imageUrl?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = stringResource(R.string.country_wikipedia_image, countryName),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .clip(MaterialTheme.shapes.medium),
                )
            }
            Text(wiki.info.extract, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.country_wikipedia_source),
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
