package com.jitu.githubexplorer.core.network

import com.jitu.githubexplorer.core.common.AppError
import com.jitu.githubexplorer.core.common.AppResult
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Executes a network call and maps any failure to a typed [AppError]. */
suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e // never swallow coroutine cancellation
    } catch (e: IOException) {
        AppResult.Error(AppError.Network)
    } catch (e: HttpException) {
        AppResult.Error(
            when (e.code()) {
                404 -> AppError.NotFound
                403, 429 -> AppError.RateLimited
                in 500..599 -> AppError.Server(e.code())
                else -> AppError.Unknown(e)
            }
        )
    } catch (e: Exception) {
        AppResult.Error(AppError.Unknown(e))
    }
