package com.barbearia.pedro.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTOs for authentication API communication.
 * Field names use @SerializedName to map between
 * Python snake_case (backend) and Kotlin camelCase.
 */

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class PhoneLoginRequestDto(
    val phone: String,
    val password: String
)

data class PhoneRegisterRequestDto(
    val name: String,
    val phone: String,
    val password: String
)

data class TokenResponseDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("is_guest") val isGuest: Boolean = false
)

data class RefreshTokenRequestDto(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserUpdateDto(
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null
)

data class UserResponseDto(
    val id: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val role: String = "CLIENT",
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("is_guest") val isGuest: Boolean = false,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)
