package com.vitalis.mobile.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.mobile.data.local.SessionSyncState
import com.vitalis.mobile.data.local.toModel
import com.vitalis.mobile.data.repository.SessionRepository
import com.vitalis.mobile.data.sync.SyncScheduler
import com.vitalis.model.ClinicalEvent
import com.vitalis.model.Measurement
import com.vitalis.model.Session
import com.vitalis.model.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionDetailUiState(
    val session: Session? = null,
    val syncPending: Boolean = false,
    val events: List<ClinicalEvent> = emptyList(),
    val measurements: List<Measurement> = emptyList(),
    val message: String? = null,
) {
    val isActive: Boolean get() = session?.status == SessionStatus.ACTIVE
}

class SessionDetailViewModel(
    private val sessionId: String,
    private val sessionRepository: SessionRepository,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionDetailUiState())
    val state: StateFlow<SessionDetailUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            sessionRepository.observeSession(sessionId).collect { entity ->
                _state.update {
                    it.copy(
                        session = entity?.toModel(),
                        syncPending = entity != null && entity.syncState != SessionSyncState.SYNCED,
                    )
                }
            }
        }
        viewModelScope.launch {
            sessionRepository.observeEvents(sessionId).collect { events ->
                _state.update { it.copy(events = events) }
            }
        }
        loadMeasurements()
    }

    fun loadMeasurements() {
        viewModelScope.launch {
            try {
                val measurements = sessionRepository.refreshSessionDetail(sessionId)
                _state.update { it.copy(measurements = measurements, message = null) }
            } catch (ex: Exception) {
                _state.update {
                    it.copy(message = "Gráfica disponible cuando haya conexión y la sesión esté sincronizada.")
                }
            }
        }
    }

    fun finishSession() {
        viewModelScope.launch {
            sessionRepository.finishSession(sessionId)
            syncScheduler.requestSync()
        }
    }
}
