package com.barbearia.pedro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AppointmentCreateDto(
    @SerializedName("client_id") val clientId: String? = null,
    @SerializedName("client_name") val clientName: String? = null,
    @SerializedName("client_phone") val clientPhone: String? = null,
    @SerializedName("barber_id") val barberId: String? = null,
    @SerializedName("service_id") val serviceId: String,
    @SerializedName("start_time") val startTime: String,
    val notes: String? = null
)

data class AppointmentStatusUpdateDto(
    val status: String
)

data class TimeSlotDto(
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    @SerializedName("is_available") val isAvailable: Boolean
)

data class AppointmentResponseDto(
    val id: String,
    @SerializedName("client_id") val clientId: String,
    @SerializedName("barber_id") val barberId: String,
    @SerializedName("service_id") val serviceId: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    val status: String,
    val notes: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val client: ClientResponseDto? = null,
    val service: ServiceResponseDto? = null,
    val barber: UserResponseDto? = null
)
