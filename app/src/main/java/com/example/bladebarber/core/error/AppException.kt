package com.example.bladebarber.core.error

sealed interface AppError {
    val userMessage: String

    data object Network : AppError {
        override val userMessage = "No fue posible conectar con el servidor."
    }

    data class Server(val statusCode: Int, override val userMessage: String) : AppError

    data class Storage(override val userMessage: String) : AppError

    data object Unexpected : AppError {
        override val userMessage = "Ocurrió un error inesperado."
    }
}

class AppException(
    val error: AppError,
    cause: Throwable? = null
) : Exception(error.userMessage, cause)
