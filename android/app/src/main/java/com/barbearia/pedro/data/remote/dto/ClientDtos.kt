package com.barbearia.pedro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ClientResponseDto(
    val id: String,
    val name: String,
    val phone: String,
    val email: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class ClientCreateDto(
    val name: String,
    val phone: String,
    val email: String? = null
)
