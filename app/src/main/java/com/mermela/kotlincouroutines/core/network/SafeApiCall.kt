package com.mermela.kotlincouroutines.core.network

import com.mermela.kotlincouroutines.core.common.AppError
import com.mermela.kotlincouroutines.core.common.AppResult
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Centralized error mapping: converts network-level exceptions into typed [AppError].
 * Every repository call goes through this, so we never scatter try/catch across the codebase.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> {
    return try {
        AppResult.Success(block())
    } catch (e: SocketTimeoutException) {
        AppResult.Error(AppError.Timeout)
    } catch (e: IOException) {
        AppResult.Error(AppError.NetworkUnavailable)
    } catch (e: HttpException) {
        AppResult.Error(e.code().toAppError())
    } catch (e: SerializationException) {
        AppResult.Error(AppError.Unknown(e.message))
    } catch (e: Exception) {
        AppResult.Error(AppError.Unknown(e.message))
    }
}

private fun Int.toAppError(): AppError = when (this) {
    404 -> AppError.NotFound
    429 -> AppError.RateLimited
    in 500..599 -> AppError.ServerError(this)
    else -> AppError.ServerError(this)
}
