package com.atlasrush.app.countries.repository

import com.atlasrush.app.core.database.CountryDao
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.core.network.ApiService
import com.atlasrush.app.core.network.safeApiCall
import com.atlasrush.app.countries.entity.CountryEntity
import kotlinx.coroutines.flow.Flow

/** La app siempre lee los países de Room; la API solo sirve para refrescar esa copia. */
class CountryRepository(
    private val api: ApiService,
    private val dao: CountryDao,
) {
    val cachedCount: Flow<Int> = dao.observeCount()

    /** Todos los países guardados (para el Atlas). */
    val all: Flow<List<CountryEntity>> = dao.observeAll()

    suspend fun count(): Int = dao.count()

    suspend fun find(code: String): CountryEntity? = dao.find(code)

    /** Descarga los países y reemplaza la caché. Si falla, la caché anterior se conserva. */
    suspend fun sync(): ApiResult<Unit> = safeApiCall {
        val countries = api.countries()
        if (countries.isNotEmpty()) dao.replaceAll(countries.map { it.toEntity() })
    }
}
