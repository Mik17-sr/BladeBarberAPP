package com.example.bladebarber.features.auth.domain.usecases

import com.example.bladebarber.features.auth.domain.repositories.AuthRepository

class RequestPasswordResetUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): String = repository.requestPasswordReset(email)
}
