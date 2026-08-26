package com.barbearia.pedro.domain.usecase

import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.util.Resource
import javax.inject.Inject

/**
 * UseCase for clearing tokens and resetting user session.
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Resource<Unit> {
        return authRepository.logout()
    }
}
