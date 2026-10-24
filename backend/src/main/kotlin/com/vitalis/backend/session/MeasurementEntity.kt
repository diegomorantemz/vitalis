package com.vitalis.backend.session

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "measurements")
class MeasurementEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(name = "session_id", nullable = false)
    var sessionId: UUID = UUID.randomUUID(),

    @Column(name = "recorded_at", nullable = false)
    var recordedAt: Instant = Instant.now(),

    @Column(nullable = false)
    var bpm: Double = 0.0,

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "ibi_ms", nullable = false, columnDefinition = "integer[]")
    var ibiMs: List<Int> = emptyList(),
)
