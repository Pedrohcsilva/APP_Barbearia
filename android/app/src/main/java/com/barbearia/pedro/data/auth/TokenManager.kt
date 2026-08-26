package com.barbearia.pedro.data.auth

/**
 * Interface for secure token storage operations.
 *
 * Tokens (access and refresh) are stored securely using
 * EncryptedSharedPreferences backed by Android Keystore.
 *
 * All operations are suspend functions to ensure they
 * run off the main thread.
 */
interface TokenManager {
    suspend fun saveAccessToken(token: String)
    suspend fun saveRefreshToken(token: String)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun clearTokens()
    suspend fun isLoggedIn(): Boolean
}
