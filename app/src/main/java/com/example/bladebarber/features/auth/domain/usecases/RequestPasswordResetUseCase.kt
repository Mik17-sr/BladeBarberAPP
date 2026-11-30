package com.example.bladebarber.features.auth.domain.usecases

import com.example.bladebarber.features.auth.domain.repositories.AuthRepository

class RequestPasswordResetUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): String = repository.requestPasswordReset(email)
    suspend fun reset(email: String, token: String, password: String): String =
        repository.resetPassword(email, token, password)
}
