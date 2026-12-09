package com.atlasrush.app.core

import com.atlasrush.app.auth.entity.AuthResponseDto
import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.countries.entity.CountryDto
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ApiContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun leeUnPaisComoLoMandaLaApi() {
        val country = json.decodeFromString<CountryDto>(
            """{"code":"MX","name_en":"Mexico","name_es":"México","capital":"Mexico City",
            "region":"Americas","subregion":"North America","lat":23.0,"lng":-102.0,
            "area":1964375.0,"flag_emoji":"🇲🇽"}"""
        )
        assertEquals("México", country.toEntity().nameEs)
    }

    @Test
    fun leeLaRespuestaDeLogin() {
        val response = json.decodeFromString<AuthResponseDto>(
            """{"access_token":"abc","token_type":"bearer",
            "player":{"id":"1","username":"ana","total_points":6450,"title":"Explorador"}}"""
        )
        assertEquals("abc", response.accessToken)
        assertEquals(6450, response.player.totalPoints)
    }

    @Test
    fun traduceLosErroresDeRed() = runBlocking {
        assertEquals(
            ApiResult.Failure(ApiError.NoConnection),
            safeApiCall<Unit> { throw IOException() },
        )
        assertEquals(
            ApiResult.Failure(ApiError.Http(409)),
            safeApiCall<Unit> { throw HttpException(Response.error<Unit>(409, "".toResponseBody())) },
        )
    }
}
