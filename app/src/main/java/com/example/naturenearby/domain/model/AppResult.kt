package com.example.naturenearby.domain.model

/** Результат операции: либо данные, либо типизированная ошибка. */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Типы ошибок, которые умеет показывать UI. */
sealed interface AppError {
    data object NoNetwork : AppError
    data object RateLimited : AppError
    data class Http(val code: Int) : AppError
    data object Parsing : AppError
    data class Unknown(val message: String?) : AppError
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}
