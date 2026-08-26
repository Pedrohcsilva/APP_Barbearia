package com.barbearia.pedro.data.remote.interceptor

import com.barbearia.pedro.data.auth.TokenManager
import com.barbearia.pedro.data.remote.api.ApiConstants
import com.barbearia.pedro.data.remote.dto.RefreshTokenRequestDto
import com.barbearia.pedro.data.remote.dto.TokenResponseDto
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp Authenticator that handles HTTP 401 responses.
 *
 * When a 401 is received, this authenticator attempts to refresh
 * the access token using the stored refresh token. If successful,
 * the original request is retried with the new token.
 *
 * If refresh fails, tokens are cleared and user must re-login.
 *
 * Thread safety: synchronized block prevents concurrent refresh attempts.
 */
@Singleton
class AuthAuthenticator @Inject constructor(
    private val tokenManager: TokenManager
) : Authenticator {

    private val gson = Gson()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Prevent infinite retry loops
        if (response.request.header(HEADER_RETRY) != null) {
            runBlocking { tokenManager.clearTokens() }
            return null
        }

        synchronized(this) {
            // Check if another thread already refreshed the token
            val currentToken = runBlocking { tokenManager.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            if (currentToken != null && currentToken != requestToken) {
                // Token was already refreshed by another concurrent request
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .header(HEADER_RETRY, "true")
                    .build()
            }

            // Attempt token refresh
            val refreshToken = runBlocking { tokenManager.getRefreshToken() }
            if (refreshToken == null) {
                runBlocking { tokenManager.clearTokens() }
                return null
            }

            return try {
                val refreshBody = gson.toJson(RefreshTokenRequestDto(refreshToken))
                val refreshRequest = Request.Builder()
                    .url("${ApiConstants.BASE_URL}api/v1/auth/refresh")
                    .post(refreshBody.toRequestBody("application/json".toMediaType()))
                    .build()

                // Use a plain OkHttpClient (no interceptors) to avoid recursion
                val plainClient = OkHttpClient.Builder().build()
                val refreshResponse = plainClient.newCall(refreshRequest).execute()

                if (refreshResponse.isSuccessful) {
                    val body = refreshResponse.body?.string()
                    val tokenResponse = gson.fromJson(body, TokenResponseDto::class.java)

                    runBlocking {
                        tokenManager.saveAccessToken(tokenResponse.accessToken)
                        tokenManager.saveRefreshToken(tokenResponse.refreshToken)
                    }

                    // Retry original request with new token
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${tokenResponse.accessToken}")
                        .header(HEADER_RETRY, "true")
                        .build()
                } else {
                    // Refresh failed — clear tokens (force re-login)
                    runBlocking { tokenManager.clearTokens() }
                    null
                }
            } catch (e: Exception) {
                runBlocking { tokenManager.clearTokens() }
                null
            }
        }
    }

    private companion object {
        const val HEADER_RETRY = "X-Auth-Retry"
    }
}
