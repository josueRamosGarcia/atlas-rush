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

    @Test
    fun leeElRetoDiarioYSuRespuesta() {
        val challenge = json.decodeFromString<com.atlasrush.app.daily.entity.DailyChallengeDto>(
            """{"date":"2026-12-07","seconds_per_question":12,"already_played":false,
            "questions":[{"id":"2026-12-07-0","type":"FLAG_TO_COUNTRY","country_code":"MX",
            "options":["BR","MX","PE","CA"]}]}"""
        )
        assertEquals("MX", challenge.questions.first().countryCode)
        val sent = json.encodeToString(
            com.atlasrush.app.daily.entity.DailySubmitRequestDto.serializer(),
            com.atlasrush.app.daily.entity.DailySubmitRequestDto(
                listOf(com.atlasrush.app.daily.entity.DailyAnswerDto("2026-12-07-0", null, 0)),
            ),
        )
        assertEquals(true, sent.contains("\"question_id\"") && sent.contains("\"time_left_sec\""))
        val result = json.decodeFromString<com.atlasrush.app.daily.entity.DailySubmitResponseDto>(
            """{"correct":8,"points":3040,"position":3}"""
        )
        assertEquals(3, result.position)
    }

    @Test
    fun leeLosRankingsYElPerfilCompleto() {
        val ranking = json.decodeFromString<com.atlasrush.app.ranking.entity.RankingDto>(
            """{"mode":"MIXED","level":2,"entries":[{"position":1,"username":"ana_23","points":6450}],
            "me":{"position":1,"points":6450}}"""
        )
        assertEquals("ana_23", ranking.entries.first().username)
        assertEquals(1, ranking.me?.position)
        val anonymous = json.decodeFromString<com.atlasrush.app.ranking.entity.RankingDto>("""{"entries":[],"me":null}""")
        assertEquals(null, anonymous.me)

        val me = json.decodeFromString<com.atlasrush.app.profile.entity.PlayerDto>(
            """{"id":"1","username":"ana_23","total_points":6450,"games_played":4,"correct_answers":31,
            "total_answers":40,"best_combo":8,"title":"Explorador","accuracy":77.5}"""
        )
        assertEquals(77.5, me.accuracy, 0.001)
        assertEquals(4, me.gamesPlayed)

        val history = json.decodeFromString<List<com.atlasrush.app.profile.entity.ScoreHistoryDto>>(
            """[{"id":"1","mode":"MIXED","level":2,"correct":9,"total":10,"points":3200,"max_combo":7,
            "stars":2,"game_over":false,"duration_sec":74,"created_at":"2026-12-07T18:30:00Z"}]"""
        )
        assertEquals(2, history.first().stars)
    }
}
