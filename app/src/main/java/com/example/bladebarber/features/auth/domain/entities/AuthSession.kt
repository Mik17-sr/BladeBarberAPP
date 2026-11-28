package com.example.bladebarber.features.auth.domain.entities

data class AuthSession(
    val accessToken: String,
    val expiresAt: String,
    val user: AuthUser
)

data class AuthUser(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val role: UserRole,
    val photoUrl: String?
)

enum class UserRole {
    ADMIN,
    BARBER,
    CLIENT
}
