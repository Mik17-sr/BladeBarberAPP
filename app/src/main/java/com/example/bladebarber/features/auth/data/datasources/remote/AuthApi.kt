package com.example.bladebarber.features.auth.data.datasources.remote

import com.example.bladebarber.features.auth.data.models.AuthResponseDto
import com.example.bladebarber.features.auth.data.models.LoginRequestDto
import com.example.bladebarber.features.auth.data.models.MessageResponseDto
import com.example.bladebarber.features.auth.data.models.PasswordResetRequestDto
import com.example.bladebarber.features.auth.data.models.PasswordResetSubmitDto
import com.example.bladebarber.features.auth.data.models.RegisterRequestDto
import com.example.bladebarber.features.auth.data.models.RegistrationResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): RegistrationResponseDto

    @POST("auth/password/forgot")
    suspend fun requestPasswordReset(@Body request: PasswordResetRequestDto): MessageResponseDto

    @POST("auth/password/reset")
    suspend fun resetPassword(@Body request: PasswordResetSubmitDto): MessageResponseDto

    @POST("auth/logout")
    suspend fun logout(): MessageResponseDto
}
