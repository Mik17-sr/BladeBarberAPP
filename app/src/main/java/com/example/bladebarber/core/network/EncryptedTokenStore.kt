package com.example.bladebarber.core.network

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class EncryptedTokenStore(context: Context) : TokenStore {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    @Synchronized
    override fun accessToken(): String? {
        val encrypted = preferences.getString(TOKEN_KEY, null) ?: return null
        return try {
            val payload = Base64.decode(encrypted, Base64.NO_WRAP)
            if (payload.size <= IV_LENGTH_BYTES) {
                throw GeneralSecurityException("Stored token payload is incomplete.")
            }
            val iv = payload.copyOfRange(0, IV_LENGTH_BYTES)
            val ciphertext = payload.copyOfRange(IV_LENGTH_BYTES, payload.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, existingKey(), GCMParameterSpec(TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
        } catch (exception: GeneralSecurityException) {
            throw TokenStorageException("The saved access token could not be decrypted.", exception)
        } catch (exception: IllegalArgumentException) {
            throw TokenStorageException("The saved access token is malformed.", exception)
        }
    }

    @Synchronized
    override fun saveAccessToken(token: String) {
        if (token.isBlank()) {
            throw TokenStorageException("An empty access token cannot be stored.")
        }
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val encrypted = ByteArrayOutputStream().apply {
                write(cipher.iv)
                write(cipher.doFinal(token.toByteArray(StandardCharsets.UTF_8)))
            }.toByteArray()
            val encoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)
            if (!preferences.edit().putString(TOKEN_KEY, encoded).commit()) {
                throw TokenStorageException("The access token could not be persisted.")
            }
        } catch (exception: GeneralSecurityException) {
            throw TokenStorageException("The access token could not be encrypted.", exception)
        }
    }

    @Synchronized
    override fun clear() {
        if (!preferences.edit().remove(TOKEN_KEY).commit()) {
            throw TokenStorageException("The saved access token could not be removed.")
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = androidKeyStore()
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun existingKey(): SecretKey =
        (androidKeyStore().getKey(KEY_ALIAS, null) as? SecretKey)
            ?: throw GeneralSecurityException("The Android Keystore token key is missing.")

    private fun androidKeyStore(): KeyStore =
        KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }

    private companion object {
        const val PREFERENCES_NAME = "bladebarber_secure_auth"
        const val TOKEN_KEY = "access_token"
        const val KEY_ALIAS = "bladebarber_access_token_v1"
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_LENGTH_BYTES = 12
        const val TAG_LENGTH_BITS = 128
    }
}
