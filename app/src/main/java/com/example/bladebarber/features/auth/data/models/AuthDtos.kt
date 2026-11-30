package com.example.bladebarber.features.auth.data.models

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    val username: String,
    val password: String
)

data class RegisterRequestDto(
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String
)

data class PasswordResetRequestDto(val email: String)

data class PasswordResetSubmitDto(
    val email: String,
    val token: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

data class AuthResponseDto(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    @SerializedName("expires_at")
    val expiresAt: String,
    val user: UserDto
)

data class RegistrationResponseDto(
    val message: String,
    val user: UserDto
)

data class MessageResponseDto(val message: String)

data class UserDto(
    @SerializedName("user_id")
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val role: String,
    @SerializedName("photo")
    val photoUrl: String?
)
