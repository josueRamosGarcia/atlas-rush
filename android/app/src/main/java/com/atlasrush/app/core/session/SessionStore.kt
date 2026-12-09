package com.atlasrush.app.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

/** Datos de la sesión activa. */
data class Session(val token: String, val username: String, val totalPoints: Int)

/** Guarda la sesión y el idioma en el celular (DataStore). */
class SessionStore(private val context: Context) {

    /** La sesión actual, o null si nadie ha iniciado sesión. */
    val session: Flow<Session?> = context.dataStore.data.map { prefs ->
        val token = prefs[TOKEN] ?: return@map null
        Session(token, prefs[USERNAME].orEmpty(), prefs[TOTAL_POINTS] ?: 0)
    }

    /** Idioma elegido ("es" o "en"). El idioma real lo guarda AppCompat; esto es solo un respaldo. */
    val language: Flow<String?> = context.dataStore.data.map { it[LANGUAGE] }

    /** Última copia del perfil que mandó el servidor (JSON), para verlo sin internet. */
    val profileCache: Flow<String?> = context.dataStore.data.map { it[PROFILE_CACHE] }

    suspend fun saveProfileCache(text: String) {
        context.dataStore.edit { if (it[TOKEN] != null) it[PROFILE_CACHE] = text }
    }

    suspend fun currentToken(): String? = session.first()?.token

    suspend fun save(token: String, username: String, totalPoints: Int) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[USERNAME] = username
            it[TOTAL_POINTS] = totalPoints
            it.remove(PROFILE_CACHE) // las estadísticas guardadas eran de otra cuenta
        }
    }

    suspend fun updateTotalPoints(totalPoints: Int) {
        context.dataStore.edit { if (it[TOKEN] != null) it[TOTAL_POINTS] = totalPoints }
    }

    suspend fun setLanguage(tag: String) {
        context.dataStore.edit { it[LANGUAGE] = tag }
    }

    /**
     * Cierra la sesión. Con [expiredToken] solo la cierra si ese sigue siendo el token guardado,
     * para que una respuesta atrasada no saque a quien acaba de volver a entrar.
     */
    suspend fun clear(expiredToken: String? = null) {
        context.dataStore.edit {
            if (expiredToken == null || it[TOKEN] == expiredToken) {
                it.remove(TOKEN)
                it.remove(USERNAME)
                it.remove(TOTAL_POINTS)
                it.remove(PROFILE_CACHE)
            }
        }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token")
        val USERNAME = stringPreferencesKey("username")
        val TOTAL_POINTS = intPreferencesKey("total_points")
        val PROFILE_CACHE = stringPreferencesKey("profile_cache")
        val LANGUAGE = stringPreferencesKey("language")
    }
}
