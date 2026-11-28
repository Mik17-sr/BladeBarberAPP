package com.example.bladebarber.features.auth.domain.usecases

import com.example.bladebarber.features.auth.domain.entities.AuthSession
import com.example.bladebarber.features.auth.domain.repositories.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): AuthSession =
        repository.login(username, password)
}
