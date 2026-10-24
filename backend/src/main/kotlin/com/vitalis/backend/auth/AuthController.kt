package com.vitalis.backend.auth

import com.vitalis.model.CurrentUser
import com.vitalis.model.LoginRequest
import com.vitalis.model.TokenResponse
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService,
) {

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): TokenResponse = authService.login(request)

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal jwt: Jwt): CurrentUser {
        val user = authService.findUser(jwt.subject)
        return CurrentUser(
            id = user.id.toString(),
            email = user.email,
            fullName = user.fullName,
            role = user.role,
        )
    }
}
