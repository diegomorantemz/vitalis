package com.vitalis.mobile.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.mobile.data.repository.SessionRepository
import com.vitalis.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionsUiState(
    val loading: Boolean = false,
    val sessions: List<Session> = emptyList(),
    val error: String? = null,
)

class SessionsViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionsUiState())
    val state: StateFlow<SessionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val sessions = sessionRepository.sessions()
                _state.update { it.copy(loading = false, sessions = sessions) }
            } catch (ex: Exception) {
                _state.update { it.copy(loading = false, error = "No se pudieron cargar las sesiones") }
            }
        }
    }
}
