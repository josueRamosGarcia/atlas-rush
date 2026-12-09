package com.atlasrush.app.core

import com.atlasrush.app.auth.entity.AuthResponseDto
import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.countries.entity.CountryDto
import com.atlasrush.app.game.entity.ScoreRequestDto
import com.atlasrush.app.game.entity.ScoreResponseDto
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
    fun leeLaRespuestaDeUnPuntajeYElProgreso() {
        val score = json.decodeFromString<ScoreResponseDto>(
            """{"score":{"id":"1","mode":"MIXED","level":2},"stars":2,
            "new_total_points":7000,"title":"Explorador"}"""
        )
        assertEquals(2, score.stars)
        assertEquals(7000, score.newTotalPoints)

        val progress = json.decodeFromString<Map<String, Map<String, Int>>>(
            """{"FLAG_TO_COUNTRY":{"1":3,"2":1}}"""
        )
        assertEquals(1, progress.getValue("FLAG_TO_COUNTRY").getValue("2"))
    }

    @Test
    fun escribeElPuntajeComoLoEsperaLaApi() {
        val body = json.encodeToString(
            ScoreRequestDto.serializer(),
            ScoreRequestDto("MIXED", 1, 9, 10, 3200, 7, gameOver = false, durationSec = 74),
        )
        assertEquals(
            """{"mode":"MIXED","level":1,"correct":9,"total":10,"points":3200,""" +
                """"max_combo":7,"game_over":false,"duration_sec":74}""",
            body,
        )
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
