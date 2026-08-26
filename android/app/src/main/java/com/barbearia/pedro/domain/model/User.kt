package com.barbearia.pedro.domain.model

/**
 * Domain model representing an authenticated user.
 * Independent of framework or database dependencies.
 */
data class User(
    val id: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val role: String = "CLIENT",
    val isActive: Boolean = true,
    val isGuest: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
)
