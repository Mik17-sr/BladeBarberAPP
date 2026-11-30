package com.example.bladebarber.features.auth.data.repositories

import com.example.bladebarber.core.network.ApiErrorMapper
import com.example.bladebarber.core.network.TokenStore
import com.example.bladebarber.features.auth.data.datasources.remote.AuthRemoteDataSource
import com.example.bladebarber.features.auth.data.mappers.AuthMapper
import com.example.bladebarber.features.auth.data.models.RegisterRequestDto
import com.example.bladebarber.features.auth.domain.entities.AuthSession
import com.example.bladebarber.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val tokenStore: TokenStore
) : AuthRepository {
    override suspend fun login(username: String, password: String): AuthSession = execute {
        val session = AuthMapper.toSession(remoteDataSource.login(username, password))
        withContext(Dispatchers.IO) {
            tokenStore.saveAccessToken(session.accessToken)
        }
        session
    }

    override suspend fun register(
        name: String,
        username: String,
        email: String,
        phone: String,
        password: String,
        passwordConfirmation: String
    ) = execute {
        remoteDataSource.register(
            RegisterRequestDto(
                name = name.trim(),
                username = username.trim(),
                email = email.trim(),
                phone = phone.trim(),
                password = password,
                passwordConfirmation = passwordConfirmation
            )
        )
        Unit
    }

    override suspend fun requestPasswordReset(email: String): String = execute {
        remoteDataSource.requestPasswordReset(email.trim()).message
    }

    override suspend fun resetPassword(email: String, token: String, password: String): String = execute {
        remoteDataSource.resetPassword(email.trim(), token.trim(), password).message
    }

    override suspend fun logout() {
        var failure: Exception? = null
        try {
            val hasToken = withContext(Dispatchers.IO) { tokenStore.accessToken() != null }
            if (hasToken) {
                remoteDataSource.logout()
            }
        } catch (exception: Exception) {
            failure = exception
        }

        try {
            withContext(Dispatchers.IO) { tokenStore.clear() }
        } catch (exception: Exception) {
            if (failure == null) failure = exception
        }

        failure?.let { throw ApiErrorMapper.map(it) }
    }

    private suspend fun <T> execute(block: suspend () -> T): T =
        try {
            block()
        } catch (exception: Exception) {
            throw ApiErrorMapper.map(exception)
        }
}
