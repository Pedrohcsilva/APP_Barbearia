package com.barbearia.pedro.presentation.screens.notifications

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: NotificationType,
    val isRead: Boolean = false
)

enum class NotificationType {
    CONFIRMATION,
    REMINDER,
    PROMOTION,
    ALERT
}

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val notifications: List<AppNotification> = emptyList()
)

@HiltViewModel
class NotificationsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        val now = LocalDateTime.now()
        val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

        val initialList = listOf(
            AppNotification(
                id = "1",
                title = "Agendamento Confirmado",
                message = "Seu corte com o Pedro Barbeiro está confirmado.",
                timestamp = "Hoje às ${now.minusHours(1).format(timeFormat)}",
                type = NotificationType.CONFIRMATION,
                isRead = false
            ),
            AppNotification(
                id = "2",
                title = "Lembrete de Horário",
                message = "Não se esqueça do seu atendimento agendado na barbearia.",
                timestamp = "Ontem",
                type = NotificationType.REMINDER,
                isRead = true
            ),
            AppNotification(
                id = "3",
                title = "Clube Fidelidade VIP",
                message = "Você completou mais um atendimento! Faltam 7 para o seu corte grátis.",
                timestamp = "3 dias atrás",
                type = NotificationType.PROMOTION,
                isRead = true
            )
        )

        _uiState.update { it.copy(notifications = initialList) }
    }

    fun markAsRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == id) it.copy(isRead = true) else it
                }
            )
        }
    }
}
