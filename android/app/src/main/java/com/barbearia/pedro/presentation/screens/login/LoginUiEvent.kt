package com.barbearia.pedro.presentation.screens.login

sealed class LoginUiEvent {
    // Login mode switching
    data object SwitchToPhoneLogin : LoginUiEvent()
    data object SwitchToEmailLogin : LoginUiEvent()
    data object SwitchToRegisterScreen : LoginUiEvent()
    data object SwitchToLoginScreen : LoginUiEvent()

    // Phone login fields
    data class PhoneChanged(val phone: String) : LoginUiEvent()

    // Email login fields
    data class EmailChanged(val email: String) : LoginUiEvent()

    // Common login fields
    data class PasswordChanged(val password: String) : LoginUiEvent()
    data object TogglePasswordVisibility : LoginUiEvent()
    data object SubmitLogin : LoginUiEvent()

    // Register fields
    data class RegisterNameChanged(val name: String) : LoginUiEvent()
    data class RegisterPhoneChanged(val phone: String) : LoginUiEvent()
    data class RegisterPasswordChanged(val password: String) : LoginUiEvent()
    data object ToggleRegisterPasswordVisibility : LoginUiEvent()
    data object SubmitRegister : LoginUiEvent()

    // Guest
    data object LoginAsGuest : LoginUiEvent()

    // Misc
    data object ClearGeneralError : LoginUiEvent()
}
