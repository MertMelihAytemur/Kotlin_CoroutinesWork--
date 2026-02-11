package com.mermela.kotlincouroutines.core.common

sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object Timeout : AppError
    data object NotFound : AppError
    data object RateLimited : AppError
    data class ServerError(val code: Int) : AppError
    data class Unknown(val message: String?) : AppError
}
