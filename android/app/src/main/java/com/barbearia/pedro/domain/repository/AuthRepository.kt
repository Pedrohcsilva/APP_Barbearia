package com.barbearia.pedro.domain.repository

import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Interface contract for authentication operations and user session.
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): Resource<User>
    suspend fun loginWithPhone(phone: String, password: String): Resource<User>
    suspend fun registerWithPhone(name: String, phone: String, password: String): Resource<User>
    suspend fun loginAsGuest(): Resource<User>
    fun getCurrentUser(): Flow<Resource<User>>
    suspend fun updateProfile(name: String?, phone: String?, email: String?): Resource<User>
    suspend fun logout(): Resource<Unit>
    suspend fun isLoggedIn(): Boolean
    suspend fun refreshToken(): Resource<Unit>
}
