package com.barbearia.pedro.presentation.screens.login

import com.barbearia.pedro.domain.model.User

/**
 * Represents the current mode/tab on the login screen.
 */
enum class LoginMode {
    PHONE,
    EMAIL
}

/**
 * Represents the current screen shown within the login flow.
 */
enum class LoginScreenMode {
    LOGIN,
    REGISTER
}

data class LoginUiState(
    val screenMode: LoginScreenMode = LoginScreenMode.LOGIN,
    val loginMode: LoginMode = LoginMode.PHONE,
    // Phone fields
    val phone: String = "",
    val phoneError: String? = null,
    // Email fields
    val email: String = "",
    val emailError: String? = null,
    // Common fields
    val password: String = "",
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    // Register fields
    val registerName: String = "",
    val registerNameError: String? = null,
    val registerPhone: String = "",
    val registerPhoneError: String? = null,
    val registerPassword: String = "",
    val registerPasswordError: String? = null,
    val isRegisterPasswordVisible: Boolean = false,
    // State
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val loggedInUser: User? = null
)
