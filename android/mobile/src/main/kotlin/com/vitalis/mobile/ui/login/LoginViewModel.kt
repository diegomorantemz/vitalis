package com.vitalis.mobile.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.mobile.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class LoginUiState(
    val email: String = "paciente@vitalis.local",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) {
        _state.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _state.update { it.copy(password = value, error = null) }
    }

    fun submit() {
        val current = _state.value
        if (current.loading) return
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                authRepository.login(current.email.trim(), current.password)
                _state.update { it.copy(loading = false, loggedIn = true) }
            } catch (ex: HttpException) {
                val message = if (ex.code() == 401) {
                    "Correo o contraseña incorrectos"
                } else {
                    "Error del servidor (${ex.code()})"
                }
                _state.update { it.copy(loading = false, error = message) }
            } catch (ex: Exception) {
                _state.update { it.copy(loading = false, error = "No se pudo conectar con el servidor") }
            }
        }
    }
}
