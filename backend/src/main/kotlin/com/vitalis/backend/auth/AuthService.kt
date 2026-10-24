package com.vitalis.backend.auth

import com.vitalis.backend.user.User
import com.vitalis.backend.user.UserRepository
import com.vitalis.model.LoginRequest
import com.vitalis.model.TokenResponse
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenService: JwtTokenService,
) {

    fun login(request: LoginRequest): TokenResponse {
        val user = userRepository.findByEmail(request.email.trim().lowercase())
            ?.takeIf { passwordEncoder.matches(request.password, it.passwordHash) }
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas")

        return TokenResponse(
            accessToken = jwtTokenService.issueToken(user),
            role = user.role,
        )
    }

    fun findUser(id: String): User =
        userRepository.findById(java.util.UUID.fromString(id))
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado") }
}
