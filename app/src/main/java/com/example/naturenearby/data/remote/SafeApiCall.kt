package com.example.naturenearby.data.remote

import com.example.naturenearby.domain.model.AppError
import com.example.naturenearby.domain.model.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Оборачивает сетевой вызов в [AppResult]. Корутинные исключения отмены пробрасываются дальше,
 * чтобы не ломать структурированную конкурентность.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    AppResult.Failure(
        if (e.code() == 429) AppError.RateLimited else AppError.Http(e.code())
    )
} catch (e: IOException) {
    AppResult.Failure(AppError.NoNetwork)
} catch (e: SerializationException) {
    AppResult.Failure(AppError.Parsing)
} catch (e: Exception) {
    AppResult.Failure(AppError.Unknown(e.message))
}
