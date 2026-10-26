package com.vitalis.mobile.data.repository

import com.vitalis.mobile.data.TokenStore
import com.vitalis.mobile.data.api.VitalisApi
import com.vitalis.model.LoginRequest
import com.vitalis.model.Role

class AuthRepository(
    private val api: VitalisApi,
    private val tokenStore: TokenStore,
) {

    val isLoggedIn: Boolean
        get() = tokenStore.token != null && tokenStore.userId != null

    suspend fun login(email: String, password: String): Role {
        val response = api.login(LoginRequest(email = email, password = password))
        tokenStore.token = response.accessToken
        tokenStore.userId = api.me().id
        return response.role
    }

    fun logout() {
        tokenStore.clear()
    }
}
