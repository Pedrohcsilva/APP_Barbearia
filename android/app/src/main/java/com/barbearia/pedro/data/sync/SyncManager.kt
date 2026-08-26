package com.barbearia.pedro.data.sync

import com.barbearia.pedro.data.local.dao.AppointmentDao
import com.barbearia.pedro.data.local.dao.ServiceDao
import com.barbearia.pedro.data.local.entity.AppointmentEntity
import com.barbearia.pedro.data.local.entity.ServiceEntity
import com.barbearia.pedro.data.remote.api.BarbeariaApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    private val api: BarbeariaApi,
    private val serviceDao: ServiceDao,
    private val appointmentDao: AppointmentDao,
    private val connectivityObserver: ConnectivityObserver
) {

    suspend fun syncAll(): Boolean = withContext(Dispatchers.IO) {
        val status = connectivityObserver.observe().first()
        if (status != ConnectivityObserver.Status.Available) {
            return@withContext false
        }

        try {
            // 1. Sync Services
            val servicesResponse = api.getServices()
            if (servicesResponse.isSuccessful && servicesResponse.body() != null) {
                val serviceEntities = servicesResponse.body()!!.map {
                    ServiceEntity(
                        id = it.id,
                        name = it.name,
                        description = it.description,
                        durationMinutes = it.durationMinutes,
                        price = it.price,
                        isActive = it.isActive,
                        updatedAt = it.updatedAt
                    )
                }
                serviceDao.insertServices(serviceEntities)
            }

            // 2. Sync Today's Appointments
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val appointmentsResponse = api.getAppointments(date = todayStr)
            if (appointmentsResponse.isSuccessful && appointmentsResponse.body() != null) {
                val appointmentEntities = appointmentsResponse.body()!!.map {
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
                appointmentDao.insertAppointments(appointmentEntities)
            }

            true
        } catch (e: Exception) {
            false
        }
    }
}
