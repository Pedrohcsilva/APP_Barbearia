package com.barbearia.pedro.data.remote.interceptor

import com.barbearia.pedro.data.auth.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp interceptor that automatically adds the JWT access token
 * to the Authorization header of outgoing requests.
 *
 * Auth endpoints (login, register, refresh) are excluded since
 * they don't require authentication.
 *
 * Note: runBlocking is acceptable here because OkHttp interceptors
 * execute on OkHttp's own thread pool, never on the main thread.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Skip auth endpoints — they don't need a Bearer token
        if (AUTH_PATHS.any { path.contains(it) }) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking { tokenManager.getAccessToken() }

        val request = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }

    private companion object {
        val AUTH_PATHS = listOf(
            "/auth/login",
            "/auth/login-phone",
            "/auth/register",
            "/auth/register-phone",
            "/auth/refresh",
            "/auth/guest"
        )
    }
}
