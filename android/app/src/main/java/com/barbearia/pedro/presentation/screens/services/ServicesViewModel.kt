package com.barbearia.pedro.presentation.screens.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.ServiceRepository
import com.barbearia.pedro.domain.usecase.GetCurrentUserUseCase
import com.barbearia.pedro.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServicesUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val services: List<Service> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class ServicesViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServicesUiState())
    val uiState: StateFlow<ServicesUiState> = _uiState.asStateFlow()

    init {
        loadUser()
        loadServices()
    }

    private fun loadUser() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(user = result.data) }
                }
            }
        }
    }

    fun loadServices() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            serviceRepository.getServices().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(isLoading = false, services = result.data, errorMessage = null)
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    }
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }
}
