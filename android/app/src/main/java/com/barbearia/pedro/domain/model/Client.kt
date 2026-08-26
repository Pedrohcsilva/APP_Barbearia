package com.barbearia.pedro.domain.model

data class Client(
    val id: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val totalAppointments: Int = 0,
    val lastAppointmentDate: String? = null
)
