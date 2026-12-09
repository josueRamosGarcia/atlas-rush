package com.atlasrush.app.core.network

import okhttp3.Interceptor
import okhttp3.Response

/** Identifica a la app ante los servidores (Wikimedia lo exige; se usa en la Fase 3). */
class UserAgentInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(
            chain.request().newBuilder().header("User-Agent", USER_AGENT).build()
        )

    private companion object {
        const val USER_AGENT = "AtlasRush/1.0 (proyecto escolar; contacto: atlasrush@example.com)"
    }
}
