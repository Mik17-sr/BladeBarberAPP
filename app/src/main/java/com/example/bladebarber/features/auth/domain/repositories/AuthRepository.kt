package com.example.bladebarber.features.auth.domain.repositories

import com.example.bladebarber.features.auth.domain.entities.AuthSession

interface AuthRepository {
    suspend fun login(username: String, password: String): AuthSession
    suspend fun register(
        name: String,
        username: String,
        email: String,
        phone: String,
        password: String,
        passwordConfirmation: String
    )
    suspend fun requestPasswordReset(email: String): String
    suspend fun resetPassword(email: String, token: String, password: String): String
    suspend fun logout()
}
