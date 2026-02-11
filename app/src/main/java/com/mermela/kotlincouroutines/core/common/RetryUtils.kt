package com.mermela.kotlincouroutines.core.common

import kotlinx.coroutines.delay

/**
 * Retries [block] up to [maxRetries] times with exponential backoff.
 * Only retries on transient errors (network, timeout, server 5xx).
 * Non-retryable errors (404, 429) are returned immediately.
 */
suspend fun <T> retryWithBackoff(
    maxRetries: Int = 3,
    initialDelayMs: Long = 500,
    factor: Double = 2.0,
    block: suspend () -> AppResult<T>,
): AppResult<T> {
    var currentDelay = initialDelayMs
    repeat(maxRetries) { attempt ->
        val result = block()
        when {
            result is AppResult.Success -> return result
            result is AppResult.Error && result.error.isRetryable() -> {
                if (attempt < maxRetries - 1) {
                    delay(currentDelay)
                    currentDelay = (currentDelay * factor).toLong()
                } else {
                    return result
                }
            }
            else -> return result
        }
    }
    return block()
}

private fun AppError.isRetryable(): Boolean = when (this) {
    is AppError.NetworkUnavailable, is AppError.Timeout -> true
    is AppError.ServerError -> code in 500..599
    else -> false
}
