package com.barbearia.pedro.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Secure implementation of [TokenManager] using EncryptedSharedPreferences.
 *
 * Tokens are encrypted at rest using AES256-GCM for values and
 * AES256-SIV for keys, backed by Android Keystore.
 *
 * This ensures JWT tokens are never stored in plain text,
 * as required by the security specifications.
 */
@Singleton
class SecureTokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) : TokenManager {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    override suspend fun saveAccessToken(token: String) {
        withContext(Dispatchers.IO) {
            prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
        }
    }

    override suspend fun saveRefreshToken(token: String) {
        withContext(Dispatchers.IO) {
            prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply()
        }
    }

    override suspend fun getAccessToken(): String? {
        return withContext(Dispatchers.IO) {
            prefs.getString(KEY_ACCESS_TOKEN, null)
        }
    }

    override suspend fun getRefreshToken(): String? {
        return withContext(Dispatchers.IO) {
            prefs.getString(KEY_REFRESH_TOKEN, null)
        }
    }

    override suspend fun clearTokens() {
        withContext(Dispatchers.IO) {
            prefs.edit()
                .remove(KEY_ACCESS_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
                .apply()
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }

    private companion object {
        const val PREFS_FILE_NAME = "barbearia_secure_prefs"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}
