package com.vitalis.model

import kotlinx.serialization.Serializable

@Serializable
data class SimulationRequest(
    val patientEmail: String? = null,
    val durationSeconds: Int = 600,
)
