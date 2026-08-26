package com.barbearia.pedro.domain.repository

import com.barbearia.pedro.domain.model.Appointment
import com.barbearia.pedro.domain.model.AppointmentStatus
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface AppointmentRepository {
    fun getAppointmentsForDate(date: String): Flow<Resource<List<Appointment>>>
    suspend fun createAppointment(
        clientId: String? = null,
        clientName: String? = null,
        clientPhone: String? = null,
        barberId: String? = null,
        serviceId: String,
        startTime: String,
        notes: String? = null
    ): Resource<Appointment>
    suspend fun updateAppointmentStatus(id: String, status: AppointmentStatus): Resource<Unit>
}
