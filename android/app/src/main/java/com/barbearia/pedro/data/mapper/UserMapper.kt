package com.barbearia.pedro.data.mapper

import com.barbearia.pedro.data.local.entity.UserEntity
import com.barbearia.pedro.data.remote.dto.UserResponseDto
import com.barbearia.pedro.domain.model.User

fun UserResponseDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = role,
        isActive = isActive,
        isGuest = isGuest,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun UserResponseDto.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = role,
        isActive = isActive,
        isGuest = isGuest,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = role,
        isActive = isActive,
        isGuest = isGuest,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = role,
        isActive = isActive,
        isGuest = isGuest,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
