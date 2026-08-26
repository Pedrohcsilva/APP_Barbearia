package com.barbearia.pedro.domain.model

enum class AppointmentStatus(val displayName: String) {
    SCHEDULED("Agendado"),
    CONFIRMED("Confirmado"),
    COMPLETED("Concluído"),
    CANCELLED("Cancelado")
}

data class Appointment(
    val id: String,
    val clientId: String,
    val clientName: String,
    val clientPhone: String = "",
    val barberId: String,
    val barberName: String = "",
    val serviceId: String,
    val serviceName: String,
    val servicePrice: Double = 0.0,
    val startTime: String,
    val endTime: String,
    val status: AppointmentStatus = AppointmentStatus.SCHEDULED,
    val notes: String? = null,
    val isSynced: Boolean = true
)
