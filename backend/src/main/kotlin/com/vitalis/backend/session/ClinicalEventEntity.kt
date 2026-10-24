package com.vitalis.backend.session

import com.vitalis.model.AdministrationRoute
import com.vitalis.model.ClinicalEventType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "clinical_events")
class ClinicalEventEntity(
    @Id
    var id: UUID = UUID.randomUUID(),

    @Column(name = "session_id", nullable = false)
    var sessionId: UUID = UUID.randomUUID(),

    @Column(name = "patient_id", nullable = false)
    var patientId: UUID = UUID.randomUUID(),

    @Column(name = "occurred_at", nullable = false)
    var occurredAt: Instant = Instant.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: ClinicalEventType = ClinicalEventType.MARKER,

    @Column(name = "dose_compound")
    var doseCompound: String? = null,

    @Column(name = "dose_mg")
    var doseMg: Double? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "dose_route")
    var doseRoute: AdministrationRoute? = null,

    @Column(name = "pain_eva")
    var painEva: Int? = null,

    var anxiety: Int? = null,

    var mood: String? = null,

    var notes: String? = null,
)
