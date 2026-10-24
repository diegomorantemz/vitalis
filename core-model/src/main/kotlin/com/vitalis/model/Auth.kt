package com.vitalis.model

import kotlinx.serialization.Serializable

@Serializable
enum class Role { PACIENTE, MEDICO, ADMIN }

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class TokenResponse(
    val accessToken: String,
    val role: Role,
)

@Serializable
data class CurrentUser(
    val id: String,
    val email: String,
    val fullName: String,
    val role: Role,
)
