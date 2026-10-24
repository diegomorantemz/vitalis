package com.vitalis.backend.auth

import com.vitalis.model.Role
import org.springframework.security.oauth2.jwt.Jwt
import java.util.UUID

data class CurrentPrincipal(
    val userId: UUID,
    val role: Role,
)

fun Jwt.toPrincipal(): CurrentPrincipal =
    CurrentPrincipal(
        userId = UUID.fromString(subject),
        role = Role.valueOf(getClaimAsString("role")),
    )
