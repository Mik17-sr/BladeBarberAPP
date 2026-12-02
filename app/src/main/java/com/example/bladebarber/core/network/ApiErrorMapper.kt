package com.example.bladebarber.core.network

import com.example.bladebarber.core.error.AppError
import com.example.bladebarber.core.error.AppException
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

object ApiErrorMapper {
    fun map(exception: Exception): AppException = when (exception) {
        is AppException -> exception
        is IOException -> AppException(AppError.Network, exception)
        is HttpException -> AppException(
            AppError.Server(
                statusCode = exception.code(),
                userMessage = errorDetail(exception) ?: "Error del servidor (${exception.code()})."
            ),
            exception
        )
        is TokenStorageException -> AppException(
            AppError.Storage(exception.message ?: "No fue posible proteger la sesión."),
            exception
        )
        else -> AppException(AppError.Unexpected, exception)
    }

    private fun errorDetail(exception: HttpException): String? {
        val body = exception.response()?.errorBody()?.string() ?: return null
        return try {
            val detail = JsonParser.parseString(body).asJsonObject.get("detail")
            when {
                detail == null || detail.isJsonNull -> null
                detail.isJsonPrimitive -> detail.asString
                // FastAPI validation errors: [{"loc": [...], "msg": "..."}]
                detail.isJsonArray -> detail.asJsonArray
                    .mapNotNull { item ->
                        val error = item.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
                        val field = error.getAsJsonArray("loc")?.lastOrNull()?.asString
                        val message = error.get("msg")?.asString ?: return@mapNotNull null
                        if (field != null) "$field: $message" else message
                    }
                    .joinToString(" · ")
                    .ifBlank { null }
                else -> null
            }
        } catch (_: JsonParseException) {
            null
        } catch (_: IllegalStateException) {
            null
        }
    }
}
