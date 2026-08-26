package com.barbearia.pedro.presentation.screens.appointment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AppointmentRepository
import com.barbearia.pedro.domain.repository.ServiceRepository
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

sealed class AppointmentNavEvent {
    data object NavigateBack : AppointmentNavEvent()
    data class ShowToast(val message: String) : AppointmentNavEvent()
}

data class DayOption(
    val date: LocalDate,
    val dayName: String,
    val dayNumber: String,
    val isToday: Boolean
)

data class AppointmentUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val currentUser: User? = null,
    val isClientLocked: Boolean = false,
    val services: List<Service> = emptyList(),
    val selectedService: Service? = null,
    val availableDays: List<DayOption> = emptyList(),
    val selectedDate: String = "",
    val availableTimeSlots: List<String> = listOf("08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00", "17:30", "18:00"),
    val selectedTimeSlot: String? = null,
    val clientName: String = "",
    val clientPhone: String = "",
    val notes: String = "",
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val serviceRepository: ServiceRepository,
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<AppointmentNavEvent>()
    val navEvent: SharedFlow<AppointmentNavEvent> = _navEvent.asSharedFlow()

    init {
        val today = LocalDate.now()
        val dayOfWeekFormat = DateTimeFormatter.ofPattern("EEE", Locale("pt", "BR"))
        val days = (0..13).map { offset ->
            val date = today.plusDays(offset.toLong())
            DayOption(
                date = date,
                dayName = date.format(dayOfWeekFormat).replace(".", "").uppercase(),
                dayNumber = date.dayOfMonth.toString(),
                isToday = offset == 0
            )
        }

        _uiState.update {
            it.copy(
                availableDays = days,
                selectedDate = today.toString()
            )
        }
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is Resource.Success) {
                    val user = result.data
                    val isClient = user.role == "CLIENT"
                    _uiState.update { state ->
                        state.copy(
                            currentUser = user,
                            isClientLocked = isClient,
                            clientName = if (isClient) user.name else state.clientName,
                            clientPhone = if (isClient) (user.phone ?: "") else state.clientPhone
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            serviceRepository.getServices().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update {
                        it.copy(
                            services = result.data,
                            selectedService = result.data.firstOrNull()
                        )
                    }
                }
            }
        }
    }

    fun selectDate(date: String) {
        _uiState.update { it.copy(selectedDate = date, selectedTimeSlot = null) }
    }

    fun selectService(service: Service) = _uiState.update { it.copy(selectedService = service) }
    fun selectTimeSlot(slot: String) = _uiState.update { it.copy(selectedTimeSlot = slot) }
    fun onClientNameChange(name: String) {
        if (!_uiState.value.isClientLocked) {
            _uiState.update { it.copy(clientName = name, errorMessage = null) }
        }
    }
    fun onClientPhoneChange(phone: String) {
        if (!_uiState.value.isClientLocked) {
            _uiState.update { it.copy(clientPhone = phone, errorMessage = null) }
        }
    }
    fun onNotesChange(notes: String) = _uiState.update { it.copy(notes = notes) }

    fun submitBooking() {
        val state = _uiState.value
        val serviceId = state.selectedService?.id
        val timeSlot = state.selectedTimeSlot

        if (state.clientName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe o nome do cliente.") }
            return
        }
        if (state.clientPhone.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Informe o WhatsApp ou celular.") }
            return
        }
        if (serviceId == null) {
            _uiState.update { it.copy(errorMessage = "Selecione um serviço.") }
            return
        }
        if (timeSlot == null) {
            _uiState.update { it.copy(errorMessage = "Selecione um horário disponível.") }
            return
        }

        val fullStartTime = "${state.selectedDate}T${timeSlot}:00Z"

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val result = appointmentRepository.createAppointment(
                clientId = if (state.currentUser?.role == "CLIENT") state.currentUser.id else null,
                clientName = state.clientName.trim(),
                clientPhone = state.clientPhone.trim(),
                barberId = null,
                serviceId = serviceId,
                startTime = fullStartTime,
                notes = state.notes.ifBlank { null }
            )
            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                    _navEvent.emit(AppointmentNavEvent.ShowToast("Agendamento realizado com sucesso!"))
                    _navEvent.emit(AppointmentNavEvent.NavigateBack)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isSubmitting = true) }
                }
            }
        }
    }
}
