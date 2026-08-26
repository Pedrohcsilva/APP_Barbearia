package com.barbearia.pedro.presentation.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.model.Client
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.ClientRepository
import com.barbearia.pedro.domain.usecase.GetCurrentUserUseCase
import com.barbearia.pedro.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClientsUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val isAccessDenied: Boolean = false,
    val searchQuery: String = "",
    val clients: List<Client> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class ClientsViewModel @Inject constructor(
    private val clientRepository: ClientRepository,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClientsUiState())
    val uiState: StateFlow<ClientsUiState> = _uiState.asStateFlow()

    init {
        checkPermissionAndLoad()
    }

    private fun checkPermissionAndLoad() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is Resource.Success) {
                    val user = result.data
                    val isAdmin = user.role == "BARBER" || user.role == "ADMIN"
                    _uiState.update {
                        it.copy(
                            user = user,
                            isAccessDenied = !isAdmin
                        )
                    }
                    if (isAdmin) {
                        loadClients()
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadClients(query)
    }

    fun loadClients(query: String? = null) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            clientRepository.getClients(query).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(isLoading = false, clients = result.data, errorMessage = null)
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

    fun createClient(name: String, phone: String, email: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = clientRepository.createClient(name, phone, email)
            when (result) {
                is Resource.Success -> {
                    loadClients(_uiState.value.searchQuery.ifEmpty { null })
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }
}
