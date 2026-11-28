package com.example.bladebarber.features.auth.data.mappers

import com.example.bladebarber.features.auth.data.models.AuthResponseDto
import com.example.bladebarber.features.auth.data.models.UserDto
import com.example.bladebarber.features.auth.domain.entities.AuthSession
import com.example.bladebarber.features.auth.domain.entities.AuthUser
import com.example.bladebarber.features.auth.domain.entities.UserRole

object AuthMapper {
    fun toSession(dto: AuthResponseDto): AuthSession = AuthSession(
        accessToken = dto.accessToken,
        expiresAt = dto.expiresAt,
        user = dto.user.toDomain()
    )

    private fun UserDto.toDomain(): AuthUser = AuthUser(
        id = id,
        name = name,
        username = username,
        email = email,
        phone = phone,
        role = when (role.lowercase()) {
            "admin" -> UserRole.ADMIN
            "barber" -> UserRole.BARBER
            "client" -> UserRole.CLIENT
            else -> throw IllegalArgumentException("The API returned an unsupported user role.")
        },
        photoUrl = photoUrl
    )
}
