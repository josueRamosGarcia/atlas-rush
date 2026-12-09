package com.atlasrush.app.core.network

import com.atlasrush.app.auth.entity.AuthResponseDto
import com.atlasrush.app.auth.entity.CredentialsDto
import com.atlasrush.app.countries.entity.CountryDto
import com.atlasrush.app.game.entity.ScoreRequestDto
import com.atlasrush.app.game.entity.ScoreResponseDto
import com.atlasrush.app.profile.entity.PlayerDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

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
}
