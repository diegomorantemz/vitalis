package com.vitalis.mobile.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.mobile.data.repository.SessionRepository
import com.vitalis.mobile.data.sync.SyncScheduler
import com.vitalis.model.AdministrationRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EventMode { DOSE, ASSESSMENT }

data class RegisterEventUiState(
    val compound: String = "CBD:THC 10:1",
    val doseText: String = "",
    val route: AdministrationRoute = AdministrationRoute.SUBLINGUAL,
    val painEva: Float = 0f,
    val anxiety: Float = 1f,
    val mood: String? = null,
    val notes: String = "",
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
) {
    val doseMg: Double? get() = doseText.replace(',', '.').toDoubleOrNull()
    val canSaveDose: Boolean get() = compound.isNotBlank() && (doseMg ?: 0.0) > 0.0
}

class RegisterEventViewModel(
    private val sessionId: String,
    val mode: EventMode,
    private val sessionRepository: SessionRepository,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterEventUiState())
    val state: StateFlow<RegisterEventUiState> = _state.asStateFlow()

    fun onCompoundChange(value: String) = _state.update { it.copy(compound = value) }

    fun onDoseChange(value: String) = _state.update { it.copy(doseText = value) }

    fun onRouteChange(value: AdministrationRoute) = _state.update { it.copy(route = value) }

    fun onPainChange(value: Float) = _state.update { it.copy(painEva = value) }

    fun onAnxietyChange(value: Float) = _state.update { it.copy(anxiety = value) }

    fun onMoodChange(value: String) = _state.update { it.copy(mood = value) }

    fun onNotesChange(value: String) = _state.update { it.copy(notes = value) }

    fun save() {
        val current = _state.value
        if (current.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                when (mode) {
                    EventMode.DOSE -> sessionRepository.addDose(
                        sessionId = sessionId,
                        compound = current.compound.trim(),
                        doseMg = current.doseMg ?: 0.0,
                        route = current.route,
                    )
                    EventMode.ASSESSMENT -> sessionRepository.addAssessment(
                        sessionId = sessionId,
                        painEva = current.painEva.toInt(),
                        anxiety = current.anxiety.toInt(),
                        mood = current.mood,
                        notes = current.notes.trim().ifBlank { null },
                    )
                }
                syncScheduler.requestSync()
                _state.update { it.copy(saving = false, saved = true) }
            } catch (ex: Exception) {
                _state.update { it.copy(saving = false, error = ex.message ?: "No se pudo guardar") }
            }
        }
    }
}
