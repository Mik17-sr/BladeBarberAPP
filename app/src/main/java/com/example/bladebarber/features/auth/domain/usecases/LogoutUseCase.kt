package com.example.bladebarber.features.auth.domain.usecases

import com.example.bladebarber.features.auth.domain.repositories.AuthRepository

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}
