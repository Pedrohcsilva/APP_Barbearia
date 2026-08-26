package com.barbearia.pedro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
    val id: String,
    val clientId: String,
    val clientName: String,
    val barberId: String,
    val serviceId: String,
    val serviceName: String,
    val startTime: String,
    val endTime: String,
    val status: String,
    val notes: String?,
    val isSynced: Boolean = true
)
