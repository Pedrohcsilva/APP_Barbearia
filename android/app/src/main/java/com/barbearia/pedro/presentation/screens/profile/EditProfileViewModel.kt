package com.barbearia.pedro.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AuthRepository
import com.barbearia.pedro.domain.usecase.GetCurrentUserUseCase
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

sealed class EditProfileNavEvent {
    data object NavigateBack : EditProfileNavEvent()
    data class ShowToast(val message: String) : EditProfileNavEvent()
}

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<EditProfileNavEvent>()
    val navEvent: SharedFlow<EditProfileNavEvent> = _navEvent.asSharedFlow()

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is Resource.Success) {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            name = user.name,
                            phone = user.phone ?: "",
                            email = user.email ?: ""
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name, errorMessage = null) }
    fun onPhoneChange(phone: String) = _uiState.update { it.copy(phone = phone, errorMessage = null) }
    fun onEmailChange(email: String) = _uiState.update { it.copy(email = email, errorMessage = null) }

    fun saveProfile() {
        val state = _uiState.value
        if (state.name.trim().length < 2) {
            _uiState.update { it.copy(errorMessage = "Nome deve ter pelo menos 2 caracteres.") }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.updateProfile(
                name = state.name.trim(),
                phone = state.phone.trim().ifEmpty { null },
                email = state.email.trim().ifEmpty { null }
            )

            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _navEvent.emit(EditProfileNavEvent.ShowToast("Perfil atualizado com sucesso!"))
                    _navEvent.emit(EditProfileNavEvent.NavigateBack)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }
}
