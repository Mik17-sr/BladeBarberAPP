package com.example.bladebarber.core.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStore: TokenStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().apply {
            tokenStore.accessToken()?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }.build()
        return chain.proceed(request)
    }
}
