package com.barbearia.pedro.domain.usecase

import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.util.Resource
import javax.inject.Inject

/**
 * UseCase for authenticating user with credentials (email or phone).
 * Enforces business rules and validation before delegating to the repository.
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Login with email and password.
     */
    suspend fun loginWithEmail(email: String, password: String): Resource<User> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            return Resource.Error("O e-mail não pode estar vazio.")
        }
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            return Resource.Error("Por favor, insira um e-mail válido.")
        }
        if (password.isEmpty()) {
            return Resource.Error("A senha não pode estar vazia.")
        }
        if (password.length < 6) {
            return Resource.Error("A senha deve ter pelo menos 6 caracteres.")
        }

        return authRepository.login(trimmedEmail, password)
    }

    /**
     * Login with phone and password.
     */
    suspend fun loginWithPhone(phone: String, password: String): Resource<User> {
        val cleanedPhone = phone.replace(Regex("[^0-9]"), "")
        if (cleanedPhone.length < 10) {
            return Resource.Error("Insira um número de celular válido (DDD + número).")
        }
        if (password.isEmpty()) {
            return Resource.Error("A senha não pode estar vazia.")
        }
        if (password.length < 6) {
            return Resource.Error("A senha deve ter pelo menos 6 caracteres.")
        }

        return authRepository.loginWithPhone(cleanedPhone, password)
    }

    /**
     * Register with phone number.
     */
    suspend fun registerWithPhone(name: String, phone: String, password: String): Resource<User> {
        val trimmedName = name.trim()
        if (trimmedName.length < 2) {
            return Resource.Error("O nome deve ter pelo menos 2 caracteres.")
        }
        val cleanedPhone = phone.replace(Regex("[^0-9]"), "")
        if (cleanedPhone.length < 10) {
            return Resource.Error("Insira um número de celular válido (DDD + número).")
        }
        if (password.isEmpty()) {
            return Resource.Error("A senha não pode estar vazia.")
        }
        if (password.length < 6) {
            return Resource.Error("A senha deve ter pelo menos 6 caracteres.")
        }

        return authRepository.registerWithPhone(trimmedName, cleanedPhone, password)
    }

    /**
     * Login as guest - no credentials needed.
     */
    suspend fun loginAsGuest(): Resource<User> {
        return authRepository.loginAsGuest()
    }

    /**
     * Backward-compatible invoke for existing callers.
     */
    suspend operator fun invoke(email: String, password: String): Resource<User> {
        return loginWithEmail(email, password)
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
