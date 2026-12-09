package com.atlasrush.app.core.network

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Resultado de una llamada a la API: o trae datos o dice por qué falló. */
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

sealed interface ApiError {
    /** Sin internet o el servidor no contestó a tiempo. */
    data object NoConnection : ApiError

    /** El servidor contestó con un código de error. */
    data class Http(val code: Int) : ApiError

    /** La respuesta no tenía el formato esperado. */
    data object Unexpected : ApiError
}

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    ApiResult.Failure(ApiError.Http(e.code()))
} catch (e: IOException) {
    ApiResult.Failure(ApiError.NoConnection)
} catch (e: SerializationException) {
    ApiResult.Failure(ApiError.Unexpected)
}
