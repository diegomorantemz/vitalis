package com.vitalis.model

import kotlinx.serialization.Serializable

@Serializable
enum class SessionStatus { ACTIVE, FINISHED }

@Serializable
enum class DataSource { REAL, SIMULATED }

@Serializable
data class Session(
    val id: String,
    val patientId: String,
    val startedAt: String,
    val endedAt: String? = null,
    val status: SessionStatus,
    val source: DataSource,
)

@Serializable
data class CreateSessionRequest(
    val id: String,
    val startedAt: String,
)

@Serializable
data class FinishSessionRequest(
    val endedAt: String,
)

@Serializable
data class SessionDetail(
    val session: Session,
    val measurements: List<Measurement>,
    val events: List<ClinicalEvent>,
)
