package com.barbearia.pedro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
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
