package com.atlasrush.app.core.network

import com.atlasrush.app.auth.entity.AuthResponseDto
import com.atlasrush.app.auth.entity.CredentialsDto
import com.atlasrush.app.countries.entity.CountryDto
import com.atlasrush.app.daily.entity.DailyChallengeDto
import com.atlasrush.app.daily.entity.DailySubmitRequestDto
import com.atlasrush.app.daily.entity.DailySubmitResponseDto
import com.atlasrush.app.game.entity.ScoreRequestDto
import com.atlasrush.app.game.entity.ScoreResponseDto
import com.atlasrush.app.profile.entity.AchievementDto
import com.atlasrush.app.profile.entity.PlayerDto
import com.atlasrush.app.profile.entity.ScoreHistoryDto
import com.atlasrush.app.ranking.entity.ActivityDto
import com.atlasrush.app.ranking.entity.RankingDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Endpoints de nuestra API (ver Swagger en /docs). */
interface ApiService {
    @GET("health")
    suspend fun health(): HealthDto

    @POST("auth/register")
    suspend fun register(@Body credentials: CredentialsDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body credentials: CredentialsDto): AuthResponseDto

    @GET("players/me")
    suspend fun me(): PlayerDto

    @GET("countries")
    suspend fun countries(): List<CountryDto>

    @POST("scores")
    suspend fun submitScore(@Body score: ScoreRequestDto): ScoreResponseDto

    /** Mejores estrellas: `{"FLAG_TO_COUNTRY": {"1": 3, "2": 1}, ...}`. */
    @GET("players/me/progress")
    suspend fun progress(): Map<String, Map<String, Int>>

    /** Últimas 50 partidas del jugador. */
    @GET("scores/me")
    suspend fun myScores(): List<ScoreHistoryDto>

    @GET("daily")
    suspend fun daily(): DailyChallengeDto

    @POST("daily/submit")
    suspend fun submitDaily(@Body request: DailySubmitRequestDto): DailySubmitResponseDto

    @GET("ranking/global")
    suspend fun globalRanking(): RankingDto

    @GET("ranking/level")
    suspend fun levelRanking(@Query("mode") mode: String, @Query("level") level: Int): RankingDto

    @GET("ranking/daily")
    suspend fun dailyRanking(): RankingDto

    /** Logros desbloqueados del jugador. */
    @GET("players/me/achievements")
    suspend fun achievements(): List<AchievementDto>

    /** Últimas 20 cosas que pasaron en el juego. */
    @GET("events/activity")
    suspend fun activity(): List<ActivityDto>
}
