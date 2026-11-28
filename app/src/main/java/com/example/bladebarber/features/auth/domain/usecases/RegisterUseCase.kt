package com.example.bladebarber.features.auth.domain.usecases

import com.example.bladebarber.features.auth.domain.repositories.AuthRepository

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        username: String,
        email: String,
        phone: String,
        password: String,
        passwordConfirmation: String
    ) = repository.register(name, username, email, phone, password, passwordConfirmation)
}
