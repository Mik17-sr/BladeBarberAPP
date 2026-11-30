package com.example.bladebarber.features.auth.data.datasources.remote

import com.example.bladebarber.features.auth.data.models.AuthResponseDto
import com.example.bladebarber.features.auth.data.models.LoginRequestDto
import com.example.bladebarber.features.auth.data.models.MessageResponseDto
import com.example.bladebarber.features.auth.data.models.PasswordResetRequestDto
import com.example.bladebarber.features.auth.data.models.PasswordResetSubmitDto
import com.example.bladebarber.features.auth.data.models.RegisterRequestDto
import com.example.bladebarber.features.auth.data.models.RegistrationResponseDto

class AuthRemoteDataSource(private val api: AuthApi) {
    suspend fun login(username: String, password: String): AuthResponseDto =
        api.login(LoginRequestDto(username, password))

    suspend fun register(request: RegisterRequestDto): RegistrationResponseDto =
        api.register(request)

    suspend fun requestPasswordReset(email: String): MessageResponseDto =
        api.requestPasswordReset(PasswordResetRequestDto(email))

    suspend fun resetPassword(email: String, token: String, password: String): MessageResponseDto =
        api.resetPassword(PasswordResetSubmitDto(email, token, password, password))

    suspend fun logout(): MessageResponseDto = api.logout()
}
