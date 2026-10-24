package com.vitalis.mobile.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalis.mobile.data.repository.SessionRepository
import com.vitalis.model.SessionDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionDetailUiState(
    val loading: Boolean = true,
    val detail: SessionDetail? = null,
    val error: String? = null,
)

class SessionDetailViewModel(
    private val sessionId: String,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionDetailUiState())
    val state: StateFlow<SessionDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val detail = sessionRepository.detail(sessionId)
                _state.update { it.copy(loading = false, detail = detail) }
            } catch (ex: Exception) {
                _state.update { it.copy(loading = false, error = "No se pudo cargar la sesión") }
            }
        }
    }
}
