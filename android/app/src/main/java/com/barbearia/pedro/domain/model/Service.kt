package com.barbearia.pedro.domain.model

data class Service(
    val id: String,
    val name: String,
    val description: String?,
    val durationMinutes: Int,
    val price: Double,
    val isActive: Boolean,
    val updatedAt: String = ""
)
