package com.example.bladebarber.core.network

import com.example.bladebarber.BuildConfig
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitFactory {
    fun create(tokenStore: TokenStore): Retrofit {
        val baseUrl = BuildConfig.API_BASE_URL
        require(baseUrl.isNotBlank()) {
            "Set -PbladebarberApiBaseUrl to the deployed HTTPS API URL before using a release build."
        }
        require(baseUrl.endsWith("/")) {
            "The API base URL must end with '/'."
        }
        require(BuildConfig.DEBUG || baseUrl.startsWith("https://", ignoreCase = true)) {
            "Release builds require an HTTPS API base URL."
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
    }
}
