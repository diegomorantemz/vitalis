package com.vitalis.model

import kotlinx.serialization.Serializable

@Serializable
data class Measurement(
    val sessionId: String,
    val recordedAt: String,
    val bpm: Double,
    val ibiMs: List<Int> = emptyList(),
)

@Serializable
data class MeasurementBatch(
    val sessionId: String,
    val batchSequence: Int,
    val measurements: List<Measurement>,
)

@Serializable
data class BatchAck(
    val sessionId: String,
    val batchSequence: Int,
    val received: Int,
    val duplicate: Boolean,
)
