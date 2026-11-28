package com.example.bladebarber.core.di

import android.content.Context
import com.example.bladebarber.core.network.EncryptedTokenStore
import com.example.bladebarber.core.network.RetrofitFactory
import com.example.bladebarber.core.network.TokenStore
import com.example.bladebarber.features.auth.data.datasources.remote.AuthApi
import com.example.bladebarber.features.auth.data.datasources.remote.AuthRemoteDataSource
import com.example.bladebarber.features.auth.data.repositories.AuthRepositoryImpl
import com.example.bladebarber.features.auth.domain.repositories.AuthRepository
import com.example.bladebarber.features.auth.domain.usecases.LoginUseCase
import com.example.bladebarber.features.auth.domain.usecases.LogoutUseCase
import com.example.bladebarber.features.auth.domain.usecases.RegisterUseCase
import com.example.bladebarber.features.auth.domain.usecases.RequestPasswordResetUseCase
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.data.datasources.remote.ClientRemoteDataSource
import com.example.bladebarber.features.client.data.repositories.ClientRepositoryImpl
import com.example.bladebarber.features.client.domain.usecases.GetClientDashboardUseCase

class AppContainer(context: Context) {
    val tokenStore: TokenStore = EncryptedTokenStore(context)
    private val retrofit = RetrofitFactory.create(tokenStore)
    private val authRemoteDataSource = AuthRemoteDataSource(retrofit.create(AuthApi::class.java))
    val authRepository: AuthRepository = AuthRepositoryImpl(authRemoteDataSource, tokenStore)
    private val clientRemoteDataSource =
        ClientRemoteDataSource(retrofit.create(ClientApi::class.java))
    private val clientRepository = ClientRepositoryImpl(clientRemoteDataSource)

    val loginUseCase = LoginUseCase(authRepository)
    val registerUseCase = RegisterUseCase(authRepository)
    val requestPasswordResetUseCase = RequestPasswordResetUseCase(authRepository)
    val logoutUseCase = LogoutUseCase(authRepository)
    val getClientDashboardUseCase = GetClientDashboardUseCase(clientRepository)
}
