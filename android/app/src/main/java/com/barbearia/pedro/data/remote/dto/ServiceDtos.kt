package com.barbearia.pedro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ServiceResponseDto(
    val id: String,
    val name: String,
    val description: String?,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    val price: Double,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class ServiceCreateDto(
    val name: String,
    val description: String?,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    val price: Double,
    @SerializedName("is_active") val isActive: Boolean = true
)
