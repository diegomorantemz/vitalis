package com.vitalis.backend.auth

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "vitalis.jwt")
data class JwtProperties(
    val secret: String,
    val expirationMinutes: Long = 480,
)
