package com.atlasrush.app.core.di

import android.content.Context
import com.atlasrush.app.BuildConfig
import com.atlasrush.app.auth.repository.AuthRepository
import com.atlasrush.app.core.connectivity.NetworkMonitor
import com.atlasrush.app.core.database.AtlasDatabase
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.AuthInterceptor
import com.atlasrush.app.core.network.UserAgentInterceptor
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.countries.repository.CountryRepository
import com.atlasrush.app.countries.repository.WikipediaApi
import com.atlasrush.app.countries.service.CountryInfoService
import com.atlasrush.app.daily.repository.DailyRepository
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.LastGameStore
import com.atlasrush.app.game.repository.MistakeRepository
import com.atlasrush.app.profile.repository.ProfileRepository
import com.atlasrush.app.ranking.repository.RankingRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Inyección de dependencias manual: aquí se crea una sola vez todo lo que la app comparte. */
class AppContainer(context: Context) {

    val sessionStore = SessionStore(context)
    val networkMonitor = NetworkMonitor(context)
    val database = AtlasDatabase.create(context)

    private val json = Json { ignoreUnknownKeys = true }

    private val httpClient = OkHttpClient.Builder()
        // Render gratis tarda en despertar: se espera hasta 60 s.
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(UserAgentInterceptor())
        .addInterceptor(AuthInterceptor(sessionStore))
        .build()

    /**
     * Cliente sin token para servicios de terceros (Wikipedia e imágenes con Coil).
     * Lleva el User-Agent que exige Wikimedia.
     */
    val publicHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(PUBLIC_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(PUBLIC_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(UserAgentInterceptor())
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)

    // La URL real (es/en) se pasa en cada llamada con @Url; esta base solo es obligatoria.
    private val wikipediaApi: WikipediaApi = Retrofit.Builder()
        .baseUrl("https://es.wikipedia.org/")
        .client(publicHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(WikipediaApi::class.java)

    val authRepository = AuthRepository(api, sessionStore)
    val countryRepository = CountryRepository(api, database.countryDao())
    val profileRepository = ProfileRepository(api, sessionStore, database.gameHistoryDao())
    val gameRepository = GameRepository(
        api,
        sessionStore,
        database.countryDao(),
        database.pendingScoreDao(),
        database.gameHistoryDao(),
        database.progressDao(),
    )
    val mistakeRepository = MistakeRepository(sessionStore, database.mistakeDao())
    val dailyRepository = DailyRepository(api, sessionStore)
    val rankingRepository = RankingRepository(api)
    val lastGameStore = LastGameStore()
    val countryInfoService = CountryInfoService(wikipediaApi)

    private companion object {
        const val TIMEOUT_SECONDS = 60L
        const val PUBLIC_TIMEOUT_SECONDS = 20L
    }
}
