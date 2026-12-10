package com.atlasrush.app.countries.ui

import android.content.Intent
import android.net.Uri
import android.view.MotionEvent
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.atlasrush.app.R
import com.atlasrush.app.core.ui.components.BackTopBar
import com.atlasrush.app.core.ui.components.FlagImage
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.components.currentLanguage
import com.atlasrush.app.core.ui.components.regionLabel
import com.atlasrush.app.countries.controller.CountryDetailViewModel
import com.atlasrush.app.countries.controller.WikiState
import com.atlasrush.app.countries.entity.CountryEntity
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
    Fact(stringResource(R.string.country_capital), country.capital)
    Fact(stringResource(R.string.country_region), stringResource(regionLabel(country.region)))
    Fact(stringResource(R.string.country_subregion), country.subregion)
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
private fun CountryMapSection(country: CountryEntity, language: String) {
    val context = LocalContext.current
    val countryName = country.displayName(language)
    val coordinatesStr = formatCoordinates(country.lat, country.lng, language)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.country_coordinates, coordinatesStr),
            style = MaterialTheme.typography.bodyMedium,
        )
        CountryMapView(
            lat = country.lat,
            lng = country.lng,
            countryName = countryName,
            capitalName = country.capital,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(MaterialTheme.shapes.medium),
        )
        OutlinedButton(
            onClick = {
                val uri = Uri.parse("geo:${country.lat},${country.lng}?z=6&q=${country.lat},${country.lng}(${Uri.encode(countryName)})")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    val webUri = Uri.parse("https://www.openstreetmap.org/?mlat=${country.lat}&mlon=${country.lng}#map=6/${country.lat}/${country.lng}")
                    val webIntent = Intent(Intent.ACTION_VIEW, webUri)
                    runCatching { context.startActivity(webIntent) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
            )
            Text(stringResource(R.string.country_open_in_maps))
        }
    }
}

@Composable
private fun CountryMapView(
    lat: Double,
    lng: Double,
    countryName: String,
    capitalName: String,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val htmlContent = remember(lat, lng, countryName, capitalName, isDark) {
        buildMapHtml(lat, lng, countryName, capitalName, isDark)
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        return false
                    }
                }
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = true
                    allowContentAccess = true
                    loadWithOverviewMode = false
                    useWideViewPort = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    val defaultUa = WebSettings.getDefaultUserAgent(context)
                    userAgentString = "$defaultUa AtlasRush/1.0"
                }
                setBackgroundColor(android.graphics.Color.TRANSPARENT)

                setOnTouchListener { view, event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                            view.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            view.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                    }
                    false
                }

                tag = htmlContent
                loadDataWithBaseURL("file:///android_asset/leaflet/", htmlContent, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            if (webView.tag != htmlContent) {
                webView.tag = htmlContent
                webView.loadDataWithBaseURL("file:///android_asset/leaflet/", htmlContent, "text/html", "UTF-8", null)
            }
        },
    )
}

private fun formatCoordinates(lat: Double, lng: Double, language: String): String {
    val latDir = if (lat >= 0) "N" else "S"
    val lngDir = if (lng >= 0) "E" else if (language == "es") "O" else "W"
    val formattedLat = String.format(Locale.US, "%.2f° %s", Math.abs(lat), latDir)
    val formattedLng = String.format(Locale.US, "%.2f° %s", Math.abs(lng), lngDir)
    return "$formattedLat, $formattedLng"
}

private fun buildMapHtml(
    lat: Double,
    lng: Double,
    countryName: String,
    capitalName: String,
    isDark: Boolean,
): String {
    val safeCountry = countryName.replace("'", "\\'").replace("\"", "\\\"")
    val safeCapital = capitalName.replace("'", "\\'").replace("\"", "\\\"")
    val bgColor = if (isDark) "#1c1c1e" else "#f2f4f8"
    val tileUrl = if (isDark) {
        "https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
    } else {
        "https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png"
    }

    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="file:///android_asset/leaflet/leaflet.css" />
            <script src="file:///android_asset/leaflet/leaflet.js"></script>
            <style>
                html, body, #map {
                    width: 100%;
                    height: 100%;
                    margin: 0;
                    padding: 0;
                    background-color: $bgColor;
                    overflow: hidden;
                }
                .leaflet-container {
                    font-family: -apple-system, BlinkMacSystemFont, sans-serif;
                    background-color: $bgColor;
                }
                .leaflet-popup-content-wrapper, .leaflet-popup-tip {
                    background: ${if (isDark) "#2c2c2e" else "#ffffff"};
                    color: ${if (isDark) "#ffffff" else "#000000"};
                    border-radius: 8px;
                }
                .custom-pin {
                    width: 20px;
                    height: 20px;
                    background-color: #ff3b30;
                    border: 3px solid #ffffff;
                    border-radius: 50%;
                    box-shadow: 0 2px 8px rgba(0,0,0,0.5);
                }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                function initMap() {
                    if (typeof L === 'undefined') return;

                    var map = L.map('map', {
                        zoomControl: true,
                        attributionControl: false
                    }).setView([$lat, $lng], 4);

                    var tiles = L.tileLayer('$tileUrl', {
                        maxZoom: 18,
                        subdomains: 'abcd'
                    }).addTo(map);

                    tiles.on('tileerror', function() {
                        L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 18 }).addTo(map);
                    });

                    var pinIcon = L.divIcon({
                        className: 'leaflet-div-icon',
                        html: '<div class="custom-pin"></div>',
                        iconSize: [20, 20],
                        iconAnchor: [10, 10]
                    });

                    var marker = L.marker([$lat, $lng], { icon: pinIcon }).addTo(map);
                    marker.bindPopup("<b>$safeCountry</b><br>$safeCapital").openPopup();

                    setTimeout(function() {
                        map.invalidateSize();
                    }, 200);
                }

                if (document.readyState === 'complete' || document.readyState === 'interactive') {
                    initMap();
                } else {
                    document.addEventListener('DOMContentLoaded', initMap);
                }
            </script>
        </body>
        </html>
    """.trimIndent()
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
