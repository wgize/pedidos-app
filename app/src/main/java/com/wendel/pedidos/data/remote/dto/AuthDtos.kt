package com.wendel.pedidos.data.remote.dto

import com.wendel.pedidos.domain.model.Session
import com.wendel.pedidos.domain.model.User
import com.wendel.pedidos.domain.model.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    @SerialName("full_name") val fullName: String,
    val email: String,
    val password: String,
)

@Serializable
data class RefreshRequestDto(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class UserDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val email: String,
    val role: String,
)

@Serializable
data class AuthResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: UserDto,
)

fun UserDto.toDomain(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    role = UserRole.fromRaw(role),
)

fun AuthResponseDto.toDomain(): Session = Session(
    user = user.toDomain(),
    accessToken = accessToken,
    refreshToken = refreshToken,
)
