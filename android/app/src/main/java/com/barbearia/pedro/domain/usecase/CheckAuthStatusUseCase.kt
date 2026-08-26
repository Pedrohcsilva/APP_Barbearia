package com.barbearia.pedro.domain.usecase

import com.barbearia.pedro.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * UseCase for checking if user is already logged in on app startup.
 */
class CheckAuthStatusUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean {
        return authRepository.isLoggedIn()
    }
}
