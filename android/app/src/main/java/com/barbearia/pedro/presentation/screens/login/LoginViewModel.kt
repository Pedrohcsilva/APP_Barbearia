package com.barbearia.pedro.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.usecase.LoginUseCase
import com.barbearia.pedro.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginNavigationEvent {
    data object NavigateToHome : LoginNavigationEvent()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<LoginNavigationEvent>()
    val navigationEvent: SharedFlow<LoginNavigationEvent> = _navigationEvent.asSharedFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            // Mode switching
            is LoginUiEvent.SwitchToPhoneLogin -> {
                _uiState.update { it.copy(loginMode = LoginMode.PHONE, generalError = null) }
            }
            is LoginUiEvent.SwitchToEmailLogin -> {
                _uiState.update { it.copy(loginMode = LoginMode.EMAIL, generalError = null) }
            }
            is LoginUiEvent.SwitchToRegisterScreen -> {
                _uiState.update { it.copy(screenMode = LoginScreenMode.REGISTER, generalError = null) }
            }
            is LoginUiEvent.SwitchToLoginScreen -> {
                _uiState.update { it.copy(screenMode = LoginScreenMode.LOGIN, generalError = null) }
            }

            // Phone login
            is LoginUiEvent.PhoneChanged -> {
                _uiState.update { it.copy(phone = event.phone, phoneError = null, generalError = null) }
            }

            // Email login
            is LoginUiEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.email, emailError = null, generalError = null) }
            }

            // Common login
            is LoginUiEvent.PasswordChanged -> {
                _uiState.update { it.copy(password = event.password, passwordError = null, generalError = null) }
            }
            is LoginUiEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            is LoginUiEvent.SubmitLogin -> performLogin()

            // Register
            is LoginUiEvent.RegisterNameChanged -> {
                _uiState.update { it.copy(registerName = event.name, registerNameError = null, generalError = null) }
            }
            is LoginUiEvent.RegisterPhoneChanged -> {
                _uiState.update { it.copy(registerPhone = event.phone, registerPhoneError = null, generalError = null) }
            }
            is LoginUiEvent.RegisterPasswordChanged -> {
                _uiState.update { it.copy(registerPassword = event.password, registerPasswordError = null, generalError = null) }
            }
            is LoginUiEvent.ToggleRegisterPasswordVisibility -> {
                _uiState.update { it.copy(isRegisterPasswordVisible = !it.isRegisterPasswordVisible) }
            }
            is LoginUiEvent.SubmitRegister -> performRegister()

            // Guest
            is LoginUiEvent.LoginAsGuest -> performGuestLogin()

            // Misc
            is LoginUiEvent.ClearGeneralError -> {
                _uiState.update { it.copy(generalError = null) }
            }
        }
    }

    private fun performLogin() {
        val currentState = _uiState.value
        if (currentState.isLoading) return

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            val result = when (currentState.loginMode) {
                LoginMode.PHONE -> loginUseCase.loginWithPhone(currentState.phone, currentState.password)
                LoginMode.EMAIL -> loginUseCase.loginWithEmail(currentState.email, currentState.password)
            }

            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, loggedInUser = result.data, generalError = null) }
                    _navigationEvent.emit(LoginNavigationEvent.NavigateToHome)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.message) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    private fun performRegister() {
        val currentState = _uiState.value
        if (currentState.isLoading) return

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            val result = loginUseCase.registerWithPhone(
                currentState.registerName,
                currentState.registerPhone,
                currentState.registerPassword
            )

            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, loggedInUser = result.data, generalError = null) }
                    _navigationEvent.emit(LoginNavigationEvent.NavigateToHome)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.message) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    private fun performGuestLogin() {
        if (_uiState.value.isLoading) return

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            when (val result = loginUseCase.loginAsGuest()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, loggedInUser = result.data, generalError = null) }
                    _navigationEvent.emit(LoginNavigationEvent.NavigateToHome)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.message) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
}
