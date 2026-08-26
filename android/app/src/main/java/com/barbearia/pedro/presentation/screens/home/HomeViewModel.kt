package com.barbearia.pedro.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbearia.pedro.domain.model.Appointment
import com.barbearia.pedro.domain.model.AppointmentStatus
import com.barbearia.pedro.domain.model.Service
import com.barbearia.pedro.domain.model.User
import com.barbearia.pedro.domain.repository.AppointmentRepository
import com.barbearia.pedro.domain.repository.ServiceRepository
import com.barbearia.pedro.domain.usecase.GetCurrentUserUseCase
import com.barbearia.pedro.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val todayDateFormatted: String = "",
    val todayAppointmentsCount: Int = 0,
    val completedAppointmentsCount: Int = 0,
    val nextAppointment: Appointment? = null,
    val services: List<Service> = emptyList(),
    val filteredServices: List<Service> = emptyList(),
    val selectedCategory: String = "Todos",
    val unreadNotificationsCount: Int = 0,
    val loyaltyCompletedCuts: Int = 3,
    val loyaltyTargetCuts: Int = 10,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val appointmentRepository: AppointmentRepository,
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "BR"))
        val formattedDate = dateFormat.format(Date()).replaceFirstChar { it.uppercase() }
        val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        _uiState.update { it.copy(todayDateFormatted = formattedDate, isLoading = true) }

        // 1. Load User
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is Resource.Success) {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            user = user,
                            errorMessage = null
                        )
                    }
                    loadTodayAppointments(todayIso, user)
                }
            }
        }

        // 2. Load Services
        viewModelScope.launch {
            serviceRepository.getServices().collect { result ->
                if (result is Resource.Success) {
                    val allServices = result.data
                    _uiState.update {
                        it.copy(
                            services = allServices,
                            filteredServices = filterServicesByCategory(allServices, it.selectedCategory),
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun loadTodayAppointments(todayIso: String, user: User) {
        viewModelScope.launch {
            appointmentRepository.getAppointmentsForDate(todayIso).collect { result ->
                if (result is Resource.Success) {
                    val list = result.data
                    val isClient = user.role == "CLIENT"

                    val relevantList = if (isClient) {
                        list.filter {
                            it.clientName.equals(user.name, ignoreCase = true) ||
                            (user.phone != null && it.clientPhone.contains(user.phone)) ||
                            it.clientId == user.id
                        }
                    } else {
                        list
                    }

                    val scheduledCount = relevantList.count { it.status == AppointmentStatus.SCHEDULED || it.status == AppointmentStatus.CONFIRMED }
                    val completedCount = relevantList.count { it.status == AppointmentStatus.COMPLETED }
                    val nextAppt = relevantList.firstOrNull { it.status == AppointmentStatus.SCHEDULED || it.status == AppointmentStatus.CONFIRMED }

                    _uiState.update {
                        it.copy(
                            todayAppointmentsCount = scheduledCount,
                            completedAppointmentsCount = completedCount,
                            nextAppointment = nextAppt
                        )
                    }
                }
            }
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                filteredServices = filterServicesByCategory(it.services, category)
            )
        }
    }

    private fun filterServicesByCategory(services: List<Service>, category: String): List<Service> {
        return when (category) {
            "Cortes" -> services.filter { it.name.contains("Corte", ignoreCase = true) || it.name.contains("Degradê", ignoreCase = true) || it.name.contains("Cabelo", ignoreCase = true) }
            "Barba" -> services.filter { it.name.contains("Barba", ignoreCase = true) }
            "Combos" -> services.filter { it.name.contains("Combo", ignoreCase = true) || it.name.contains("+", ignoreCase = true) }
            "Tratamentos" -> services.filter { it.name.contains("Hidratação", ignoreCase = true) || it.name.contains("Pigmentação", ignoreCase = true) }
            else -> services
        }
    }
}
