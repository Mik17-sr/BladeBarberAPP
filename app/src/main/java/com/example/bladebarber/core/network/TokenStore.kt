package com.example.bladebarber.core.network

interface TokenStore {
    fun accessToken(): String?
    fun saveAccessToken(token: String)
    fun clear()
}

class TokenStorageException(message: String, cause: Throwable? = null) : Exception(message, cause)
