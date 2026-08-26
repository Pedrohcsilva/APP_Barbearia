package com.barbearia.pedro.data.repository

import com.barbearia.pedro.data.local.dao.AppointmentDao
import com.barbearia.pedro.data.local.entity.AppointmentEntity
import com.barbearia.pedro.data.remote.api.BarbeariaApi
import com.barbearia.pedro.data.remote.dto.AppointmentCreateDto
import com.barbearia.pedro.data.remote.dto.AppointmentStatusUpdateDto
import com.barbearia.pedro.domain.model.Appointment
import com.barbearia.pedro.domain.model.AppointmentStatus
import com.barbearia.pedro.domain.repository.AppointmentRepository
import com.barbearia.pedro.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppointmentRepositoryImpl @Inject constructor(
    private val api: BarbeariaApi,
    private val appointmentDao: AppointmentDao
) : AppointmentRepository {

    override fun getAppointmentsForDate(date: String): Flow<Resource<List<Appointment>>> = flow {
        emit(Resource.Loading)

        try {
            val response = api.getAppointments(date = date)
            if (response.isSuccessful && response.body() != null) {
                val entities = response.body()!!.map {
                    AppointmentEntity(
                        id = it.id,
                        clientId = it.clientId,
                        clientName = it.client?.name ?: "Cliente",
                        barberId = it.barberId,
                        serviceId = it.serviceId,
                        serviceName = it.service?.name ?: "Serviço",
                        startTime = it.startTime,
                        endTime = it.endTime,
                        status = it.status,
                        notes = it.notes,
                        isSynced = true
                    )
                }
                appointmentDao.insertAppointments(entities)
            }
        } catch (_: Exception) {}

        appointmentDao.getAppointmentsForDateFlow(date).collect { cached ->
            val domainList = cached.map {
                Appointment(
                    id = it.id,
                    clientId = it.clientId,
                    clientName = it.clientName,
                    barberId = it.barberId,
                    serviceId = it.serviceId,
                    serviceName = it.serviceName,
                    startTime = it.startTime,
                    endTime = it.endTime,
                    status = when (it.status) {
                        "COMPLETED" -> AppointmentStatus.COMPLETED
                        "CANCELLED" -> AppointmentStatus.CANCELLED
                        "CONFIRMED" -> AppointmentStatus.CONFIRMED
                        else -> AppointmentStatus.SCHEDULED
                    },
                    notes = it.notes,
                    isSynced = it.isSynced
                )
            }
            emit(Resource.Success(domainList))
        }
    }

    override suspend fun createAppointment(
        clientId: String?,
        clientName: String?,
        clientPhone: String?,
        barberId: String?,
        serviceId: String,
        startTime: String,
        notes: String?
    ): Resource<Appointment> {
        return try {
            val response = api.createAppointment(
                AppointmentCreateDto(
                    clientId = clientId?.ifEmpty { null },
                    clientName = clientName?.ifEmpty { null },
                    clientPhone = clientPhone?.ifEmpty { null },
                    barberId = barberId?.ifEmpty { null },
                    serviceId = serviceId,
                    startTime = startTime,
                    notes = notes
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                val entity = AppointmentEntity(
                    id = dto.id,
                    clientId = dto.clientId,
                    clientName = dto.client?.name ?: "Cliente",
                    barberId = dto.barberId,
                    serviceId = dto.serviceId,
                    serviceName = dto.service?.name ?: "Serviço",
                    startTime = dto.startTime,
                    endTime = dto.endTime,
                    status = dto.status,
                    notes = dto.notes,
                    isSynced = true
                )
                appointmentDao.insertAppointment(entity)

                Resource.Success(
                    Appointment(
                        id = dto.id,
                        clientId = dto.clientId,
                        clientName = dto.client?.name ?: "Cliente",
                        barberId = dto.barberId,
                        serviceId = dto.serviceId,
                        serviceName = dto.service?.name ?: "Serviço",
                        startTime = dto.startTime,
                        endTime = dto.endTime,
                        status = AppointmentStatus.SCHEDULED,
                        notes = dto.notes
                    )
                )
            } else if (response.code() == 409) {
                Resource.Error("Esse horário acabou de ser reservado. Escolha outro horário.")
            } else {
                Resource.Error("Erro ao criar agendamento (${response.code()}).")
            }
        } catch (e: Exception) {
            Resource.Error("Falha de conexão ao criar agendamento.", e)
        }
    }

    override suspend fun updateAppointmentStatus(
        id: String,
        status: AppointmentStatus
    ): Resource<Unit> {
        return try {
            val response = api.updateAppointmentStatus(
                id = id,
                request = AppointmentStatusUpdateDto(status = status.name)
            )
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("Não foi possível atualizar o status do agendamento.")
            }
        } catch (e: Exception) {
            Resource.Error("Falha ao comunicar com o servidor.", e)
        }
    }
}
