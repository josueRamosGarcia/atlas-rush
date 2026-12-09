package com.atlasrush.app.ranking.repository

import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.ranking.entity.ActivityDto
import com.atlasrush.app.ranking.entity.RankingDto

/** Los 3 rankings vienen del servidor (necesitan internet). El token se agrega solo. */
class RankingRepository(private val api: ApiService) {
    suspend fun global(): ApiResult<RankingDto> = safeApiCall { api.globalRanking() }

    suspend fun level(mode: GameMode, level: Int): ApiResult<RankingDto> =
        safeApiCall { api.levelRanking(mode.name, level) }

    suspend fun daily(): ApiResult<RankingDto> = safeApiCall { api.dailyRanking() }

    suspend fun activity(): ApiResult<List<ActivityDto>> = safeApiCall { api.activity() }
}
