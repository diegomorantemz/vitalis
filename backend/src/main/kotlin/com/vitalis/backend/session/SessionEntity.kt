package com.vitalis.backend.session

import com.vitalis.model.DataSource
import com.vitalis.model.SessionStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "sessions")
class SessionEntity(
    @Id
    var id: UUID = UUID.randomUUID(),

    @Column(name = "patient_id", nullable = false)
    var patientId: UUID = UUID.randomUUID(),

    @Column(name = "started_at", nullable = false)
    var startedAt: Instant = Instant.now(),

    @Column(name = "ended_at")
    var endedAt: Instant? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: SessionStatus = SessionStatus.ACTIVE,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var source: DataSource = DataSource.REAL,
)
