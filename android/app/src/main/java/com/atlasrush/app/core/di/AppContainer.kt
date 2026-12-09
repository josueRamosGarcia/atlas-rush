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
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.MistakeRepository
import com.atlasrush.app.profile.repository.ProfileRepository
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

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)

    val authRepository = AuthRepository(api, sessionStore)
    val countryRepository = CountryRepository(api, database.countryDao())
    val profileRepository = ProfileRepository(api, sessionStore)
    val gameRepository = GameRepository(
        api,
        sessionStore,
        database.countryDao(),
        database.pendingScoreDao(),
        database.gameHistoryDao(),
        database.progressDao(),
    )
    val mistakeRepository = MistakeRepository(sessionStore, database.mistakeDao())

    private companion object {
        const val TIMEOUT_SECONDS = 60L
    }
}
