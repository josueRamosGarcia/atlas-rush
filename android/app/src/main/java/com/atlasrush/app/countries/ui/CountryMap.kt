package com.atlasrush.app.countries.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.atlasrush.app.R
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.countries.entity.displayCapital
import com.atlasrush.app.countries.entity.displayName
import java.util.Locale
import kotlin.math.abs

/** Estado del mapa que se muestra encima del WebView. */
private enum class MapStatus { Loading, Loaded, Failed }

/** Origen seguro (https) desde el que se sirven los archivos de `assets/`. */
private const val ASSETS_HOST = "appassets.androidplatform.net"

/** Sección "Ubicación geográfica": coordenadas, mapa interactivo y botón para abrir otra app de mapas. */
@Composable
fun CountryMapSection(country: CountryEntity, language: String) {
    val context = LocalContext.current
    val countryName = country.displayName(language)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.country_coordinates, formatCoordinates(country.lat, country.lng, language)),
            style = MaterialTheme.typography.bodyMedium,
        )
        CountryMap(
            lat = country.lat,
            lng = country.lng,
            title = countryName,
            subtitle = country.displayCapital(language),
            language = language,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(MaterialTheme.shapes.medium),
        )
        OutlinedButton(
            onClick = { openInMapsApp(context, country.lat, country.lng, countryName) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text(stringResource(R.string.country_open_in_maps))
        }
    }
}

/** Mapa de MapLibre (OpenFreeMap) en un WebView, con indicador de carga y mensaje de error con "Reintentar". */
@Composable
private fun CountryMap(
    lat: Double,
    lng: Double,
    title: String,
    subtitle: String,
    language: String,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    var status by remember { mutableStateOf(MapStatus.Loading) }
    var attempt by remember { mutableIntStateOf(0) }
    val url = remember(lat, lng, title, subtitle, dark, language) { buildMapUrl(lat, lng, title, subtitle, dark, language) }

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context -> createMapWebView(context) { newStatus -> status = newStatus } },
            update = { webView ->
                // Recarga solo si cambió el país/tema o se pulsó "Reintentar".
                val key = "$url#$attempt"
                if (webView.tag != key) {
                    webView.tag = key
                    status = MapStatus.Loading
                    webView.loadUrl(url)
                }
            },
            onRelease = { webView -> webView.destroy() },
        )
        when (status) {
            MapStatus.Loaded -> Unit
            MapStatus.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            MapStatus.Failed -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.country_map_error), textAlign = TextAlign.Center)
                OutlinedButton(onClick = { attempt++ }) { Text(stringResource(R.string.action_retry)) }
            }
        }
    }
}

/**
 * Crea el WebView del mapa.
 * - Sirve `assets/map/` por https con [WebViewAssetLoader] (sin `file://`), así los servidores
 *   de mapas reciben un origen y un Referer válidos y no se necesita contenido mixto.
 * - El puente `AtlasMap` avisa a Compose cuando el mapa cargó o falló.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
private fun createMapWebView(context: android.content.Context, onStatus: (MapStatus) -> Unit): WebView {
    val assetLoader = WebViewAssetLoader.Builder()
        .setDomain(ASSETS_HOST)
        .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
        .build()

    return WebView(context).apply {
        // AndroidView crea la vista con WRAP_CONTENT; así el WebView dice que la página mide 0 px de alto
        // y el mapa (height: 100%) queda invisible. Con MATCH_PARENT ocupa los 240 dp del contenedor.
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        setBackgroundColor(Color.TRANSPARENT)
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.userAgentString = "${settings.userAgentString} AtlasRush/1.0"

        // JavaScript llama a estos métodos desde otro hilo: se pasa al hilo principal con post().
        addJavascriptInterface(
            object {
                @JavascriptInterface
                fun onLoaded() {
                    post { onStatus(MapStatus.Loaded) }
                }

                @JavascriptInterface
                fun onFailed(@Suppress("UNUSED_PARAMETER") reason: String) {
                    post { onStatus(MapStatus.Failed) }
                }
            },
            "AtlasMap",
        )

        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                assetLoader.shouldInterceptRequest(request.url)

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                // Solo cuenta si falla la página principal (los mosaicos los vigila el propio mapa).
                if (request.isForMainFrame) onStatus(MapStatus.Failed)
            }

            // Los enlaces (p. ej. la atribución) no navegan dentro del mapa.
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                request.url.host != ASSETS_HOST
        }

        // Para poder arrastrar el mapa sin que la pantalla haga scroll al mismo tiempo.
        setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    view.parent?.requestDisallowInterceptTouchEvent(false)
            }
            false
        }
    }
}

private fun buildMapUrl(lat: Double, lng: Double, title: String, subtitle: String, dark: Boolean, language: String): String =
    Uri.Builder()
        .scheme("https")
        .authority(ASSETS_HOST)
        .path("/assets/map/map.html")
        .appendQueryParameter("lat", lat.toString())
        .appendQueryParameter("lng", lng.toString())
        .appendQueryParameter("dark", if (dark) "1" else "0")
        .appendQueryParameter("lang", language)
        .appendQueryParameter("title", title)
        .appendQueryParameter("subtitle", subtitle)
        .build()
        .toString()

/** Abre la app de mapas del teléfono; si no hay ninguna, abre OpenStreetMap en el navegador. */
private fun openInMapsApp(context: android.content.Context, lat: Double, lng: Double, label: String) {
    val geo = Uri.parse("geo:$lat,$lng?z=6&q=$lat,$lng(${Uri.encode(label)})")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, geo))
    } catch (_: ActivityNotFoundException) {
        val web = Uri.parse("https://www.openstreetmap.org/?mlat=$lat&mlon=$lng#map=6/$lat/$lng")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, web)) }
    }
}

/** Ejemplo: 23.00° N, 102.00° O (en inglés usa W). */
internal fun formatCoordinates(lat: Double, lng: Double, language: String): String {
    val latDir = if (lat >= 0) "N" else "S"
    val lngDir = when {
        lng >= 0 -> "E"
        language == "es" -> "O"
        else -> "W"
    }
    return String.format(Locale.US, "%.2f° %s, %.2f° %s", abs(lat), latDir, abs(lng), lngDir)
}
