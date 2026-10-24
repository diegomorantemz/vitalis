package com.vitalis.backend.session

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant
import java.util.UUID

data class BatchKey(
    val sessionId: UUID = UUID(0, 0),
    val batchSequence: Int = 0,
) : Serializable

@Entity
@Table(name = "measurement_batches")
@IdClass(BatchKey::class)
class MeasurementBatchEntity(
    @Id
    @Column(name = "session_id", nullable = false)
    var sessionId: UUID = UUID.randomUUID(),

    @Id
    @Column(name = "batch_sequence", nullable = false)
    var batchSequence: Int = 0,

    @Column(name = "received_at", nullable = false)
    var receivedAt: Instant = Instant.now(),
)
