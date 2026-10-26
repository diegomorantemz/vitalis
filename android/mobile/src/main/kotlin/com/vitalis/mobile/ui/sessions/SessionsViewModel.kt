package com.vitalis.mobile.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.mobile.data.repository.SessionRepository
import com.vitalis.mobile.data.sync.SyncScheduler
import com.vitalis.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionsUiState(
    val loading: Boolean = false,
    val sessions: List<Session> = emptyList(),
    val pendingCount: Int = 0,
    val message: String? = null,
)

class SessionsViewModel(
    private val sessionRepository: SessionRepository,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionsUiState())
    val state: StateFlow<SessionsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            sessionRepository.observeSessions().collect { sessions ->
                _state.update { it.copy(sessions = sessions) }
            }
        }
        viewModelScope.launch {
            sessionRepository.observePendingCount().collect { count ->
                _state.update { it.copy(pendingCount = count) }
            }
        }
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, message = null) }
        viewModelScope.launch {
            try {
                sessionRepository.refreshSessionsFromServer()
                syncScheduler.requestSync()
                _state.update { it.copy(loading = false) }
            } catch (ex: Exception) {
                _state.update {
                    it.copy(loading = false, message = "Sin conexión. Mostrando datos guardados en el teléfono.")
                }
                syncScheduler.requestSync()
            }
        }
    }

    fun createSession(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val id = sessionRepository.createSession()
                syncScheduler.requestSync()
                onCreated(id)
            } catch (ex: Exception) {
                _state.update { it.copy(message = ex.message ?: "No se pudo crear la sesión") }
            }
        }
    }
}
