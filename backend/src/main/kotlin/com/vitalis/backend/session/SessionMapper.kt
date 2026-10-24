package com.vitalis.backend.session

import com.vitalis.model.ClinicalEvent
import com.vitalis.model.Dose
import com.vitalis.model.Measurement
import com.vitalis.model.Session
import com.vitalis.model.SubjectiveAssessment
import java.time.Instant
import java.util.UUID

fun SessionEntity.toModel() = Session(
    id = id.toString(),
    patientId = patientId.toString(),
    startedAt = startedAt.toString(),
    endedAt = endedAt?.toString(),
    status = status,
    source = source,
)

fun MeasurementEntity.toModel() = Measurement(
    sessionId = sessionId.toString(),
    recordedAt = recordedAt.toString(),
    bpm = bpm,
    ibiMs = ibiMs,
)

fun ClinicalEventEntity.toModel() = ClinicalEvent(
    id = id.toString(),
    sessionId = sessionId.toString(),
    patientId = patientId.toString(),
    timestamp = occurredAt.toString(),
    type = type,
    dose = if (doseCompound != null && doseRoute != null) {
        Dose(compound = doseCompound!!, doseMg = doseMg ?: 0.0, route = doseRoute!!)
    } else {
        null
    },
    assessment = if (painEva != null && anxiety != null) {
        SubjectiveAssessment(painEva = painEva!!, anxiety = anxiety!!, mood = mood, notes = notes)
    } else {
        null
    },
)

fun ClinicalEvent.toEntity(patientId: UUID) = ClinicalEventEntity(
    id = UUID.fromString(id),
    sessionId = UUID.fromString(sessionId),
    patientId = patientId,
    occurredAt = Instant.parse(timestamp),
    type = type,
    doseCompound = dose?.compound,
    doseMg = dose?.doseMg,
    doseRoute = dose?.route,
    painEva = assessment?.painEva,
    anxiety = assessment?.anxiety,
    mood = assessment?.mood,
    notes = assessment?.notes,
)
