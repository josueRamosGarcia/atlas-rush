package com.atlasrush.app.core.network

import com.atlasrush.app.core.session.SessionStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega el token a cada petición. Si el servidor responde 401 a una petición con token,
 * la sesión ya no sirve: se borra y la navegación regresa a Login.
 */
class AuthInterceptor(private val sessionStore: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp llama esto en un hilo secundario, así que bloquear aquí no congela la pantalla.
        val token = runBlocking { sessionStore.currentToken() }
            ?: return chain.proceed(chain.request())

        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        val response = chain.proceed(request)
        if (response.code == 401) runBlocking { sessionStore.clear(expiredToken = token) }
        return response
    }
}
