package com.jitu.githubexplorer.core.common

/**
 * Wrapper used across layer boundaries so that callers never deal with raw exceptions.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}

/** Domain-level error types; the UI maps these to user-facing strings. */
sealed interface AppError {
    data object Network : AppError
    data object NotFound : AppError
    data object RateLimited : AppError
    data class Server(val code: Int) : AppError
    data class Unknown(val throwable: Throwable? = null) : AppError
}
