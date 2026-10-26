package com.vitalis.mobile.data.local

import com.vitalis.model.ClinicalEvent
import com.vitalis.model.Dose
import com.vitalis.model.Session
import com.vitalis.model.SubjectiveAssessment

fun SessionEntity.toModel() = Session(
    id = id,
    patientId = patientId,
    startedAt = startedAt,
    endedAt = endedAt,
    status = status,
    source = source,
)

fun Session.toEntity(state: SessionSyncState) = SessionEntity(
    id = id,
    patientId = patientId,
    startedAt = startedAt,
    endedAt = endedAt,
    status = status,
    source = source,
    syncState = state,
)

fun ClinicalEventEntity.toModel() = ClinicalEvent(
    id = id,
    sessionId = sessionId,
    patientId = patientId,
    timestamp = timestamp,
    type = type,
    dose = if (doseCompound != null && doseRoute != null) {
        Dose(compound = doseCompound, doseMg = doseMg ?: 0.0, route = doseRoute)
    } else {
        null
    },
    assessment = if (painEva != null && anxiety != null) {
        SubjectiveAssessment(painEva = painEva, anxiety = anxiety, mood = mood, notes = notes)
    } else {
        null
    },
)

fun ClinicalEvent.toEntity(state: EventSyncState) = ClinicalEventEntity(
    id = id,
    sessionId = sessionId,
    patientId = patientId,
    timestamp = timestamp,
    type = type,
    doseCompound = dose?.compound,
    doseMg = dose?.doseMg,
    doseRoute = dose?.route,
    painEva = assessment?.painEva,
    anxiety = assessment?.anxiety,
    mood = assessment?.mood,
    notes = assessment?.notes,
    syncState = state,
)
