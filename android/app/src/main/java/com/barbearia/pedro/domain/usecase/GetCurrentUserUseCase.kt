package com.barbearia.pedro.domain.usecase

import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * UseCase for observing current user profile and session data (Offline-First Flow).
 */
class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<Resource<User>> {
        return authRepository.getCurrentUser()
    }
}
