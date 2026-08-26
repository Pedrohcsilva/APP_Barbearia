package com.barbearia.pedro.presentation.screens.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.model.Appointment
import com.barbearia.pedro.domain.model.AppointmentStatus
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AppointmentRepository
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

sealed class AgendaNavEvent {
    data class ShowToast(val message: String) : AgendaNavEvent()
}

data class AgendaUiState(
    val isLoading: Boolean = false,
    val isCancelling: Boolean = false,
    val currentUser: User? = null,
    val selectedDate: String = "",
    val appointments: List<Appointment> = emptyList(),
    val filteredAppointments: List<Appointment> = emptyList(),
    val selectedFilter: AppointmentStatus? = null,
    val appointmentToCancel: Appointment? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AgendaViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgendaUiState())
    val uiState: StateFlow<AgendaUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<AgendaNavEvent>()
    val navEvent: SharedFlow<AgendaNavEvent> = _navEvent.asSharedFlow()

    init {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        _uiState.update { it.copy(selectedDate = todayStr) }
        loadUserAndAppointments(todayStr)
    }

    private fun loadUserAndAppointments(date: String) {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(currentUser = result.data) }
                    loadAppointments(date)
                }
            }
        }
    }

    fun loadAppointments(date: String) {
        _uiState.update { it.copy(selectedDate = date, isLoading = true) }
        val user = _uiState.value.currentUser

        viewModelScope.launch {
            appointmentRepository.getAppointmentsForDate(date).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val allList = result.data
                        // RBAC: If client, filter to only show their appointments
                        val userList = if (user?.role == "CLIENT") {
                            allList.filter {
                                it.clientName.equals(user.name, ignoreCase = true) ||
                                (user.phone != null && it.clientPhone.contains(user.phone)) ||
                                it.clientId == user.id
                            }
                        } else {
                            allList
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                appointments = userList,
                                filteredAppointments = filterList(userList, it.selectedFilter),
                                errorMessage = null
                            )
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

    fun setFilter(status: AppointmentStatus?) {
        _uiState.update {
            it.copy(
                selectedFilter = status,
                filteredAppointments = filterList(it.appointments, status)
            )
        }
    }

    fun requestCancelAppointment(appointment: Appointment) {
        _uiState.update { it.copy(appointmentToCancel = appointment) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(appointmentToCancel = null) }
    }

    fun confirmCancelAppointment() {
        val appt = _uiState.value.appointmentToCancel ?: return
        _uiState.update { it.copy(isCancelling = true, appointmentToCancel = null) }

        viewModelScope.launch {
            val result = appointmentRepository.updateAppointmentStatus(appt.id, AppointmentStatus.CANCELLED)
            _uiState.update { it.copy(isCancelling = false) }

            when (result) {
                is Resource.Success -> {
                    _navEvent.emit(AgendaNavEvent.ShowToast("Agendamento cancelado com sucesso."))
                    loadAppointments(_uiState.value.selectedDate)
                }
                is Resource.Error -> {
                    _navEvent.emit(AgendaNavEvent.ShowToast(result.message))
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun filterList(list: List<Appointment>, status: AppointmentStatus?): List<Appointment> {
        return if (status == null) list else list.filter { it.status == status }
    }
}
