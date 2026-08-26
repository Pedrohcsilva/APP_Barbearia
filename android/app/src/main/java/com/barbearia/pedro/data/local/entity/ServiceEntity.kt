package com.barbearia.pedro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String?,
    val durationMinutes: Int,
    val price: Double,
    val isActive: Boolean,
    val updatedAt: String
)
