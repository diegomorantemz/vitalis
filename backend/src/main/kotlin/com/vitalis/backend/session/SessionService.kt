package com.vitalis.backend.session

import com.vitalis.backend.auth.CurrentPrincipal
import com.vitalis.model.BatchAck
import com.vitalis.model.ClinicalEvent
import com.vitalis.model.ClinicalEventType
import com.vitalis.model.CreateSessionRequest
import com.vitalis.model.DataSource
import com.vitalis.model.FinishSessionRequest
import com.vitalis.model.Measurement
import com.vitalis.model.MeasurementBatch
import com.vitalis.model.Role
import com.vitalis.model.Session
import com.vitalis.model.SessionDetail
import com.vitalis.model.SessionStatus
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.UUID

@Service
class SessionService(
    private val sessions: SessionRepository,
    private val measurements: MeasurementRepository,
    private val batches: MeasurementBatchRepository,
    private val events: ClinicalEventRepository,
) {

    fun list(principal: CurrentPrincipal): List<Session> {
        val entities = when (principal.role) {
            Role.ADMIN -> sessions.findAllByOrderByStartedAtDesc()
            Role.MEDICO -> sessions.findForDoctor(principal.userId)
            Role.PACIENTE -> sessions.findByPatientIdOrderByStartedAtDesc(principal.userId)
        }
        return entities.map { it.toModel() }
    }

    fun detail(principal: CurrentPrincipal, sessionId: String): SessionDetail {
        val session = readableSession(principal, parseUuid(sessionId))
        return SessionDetail(
            session = session.toModel(),
            measurements = measurements.findBySessionIdOrderByRecordedAtAsc(session.id).map { it.toModel() },
            events = events.findBySessionIdOrderByOccurredAtAsc(session.id).map { it.toModel() },
        )
    }

    @Transactional
    fun create(principal: CurrentPrincipal, request: CreateSessionRequest): Session {
        requirePatient(principal)
        val id = parseUuid(request.id)
        val existing = sessions.findById(id).orElse(null)
        if (existing != null) {
            if (existing.patientId != principal.userId) throw forbidden()
            return existing.toModel()
        }
        val saved = sessions.save(
            SessionEntity(
                id = id,
                patientId = principal.userId,
                startedAt = parseInstant(request.startedAt, "startedAt"),
                status = SessionStatus.ACTIVE,
                source = DataSource.REAL,
            ),
        )
        return saved.toModel()
    }

    @Transactional
    fun finish(principal: CurrentPrincipal, sessionId: String, request: FinishSessionRequest): Session {
        val session = ownedSession(principal, parseUuid(sessionId))
        session.endedAt = parseInstant(request.endedAt, "endedAt")
        session.status = SessionStatus.FINISHED
        return session.toModel()
    }

    @Transactional
    fun addMeasurements(principal: CurrentPrincipal, sessionId: String, batch: MeasurementBatch): BatchAck {
        val id = parseUuid(sessionId)
        val session = ownedSession(principal, id)
        if (batch.sessionId != sessionId) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId del lote no coincide con la ruta")
        }
        val key = BatchKey(id, batch.batchSequence)
        if (batches.existsById(key)) {
            return BatchAck(sessionId, batch.batchSequence, received = 0, duplicate = true)
        }

        batches.save(MeasurementBatchEntity(sessionId = id, batchSequence = batch.batchSequence, receivedAt = Instant.now()))
        measurements.saveAll(batch.measurements.map { it.toEntity(session.id) })
        return BatchAck(sessionId, batch.batchSequence, received = batch.measurements.size, duplicate = false)
    }

    @Transactional
    fun addEvent(principal: CurrentPrincipal, sessionId: String, event: ClinicalEvent): ClinicalEvent {
        val id = parseUuid(sessionId)
        val session = ownedSession(principal, id)
        if (event.sessionId != sessionId) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId del evento no coincide con la ruta")
        }
        val eventId = parseUuid(event.id)
        events.findById(eventId).orElse(null)?.let { return it.toModel() }

        validateEvent(event)
        return events.save(event.toEntity(session.patientId)).toModel()
    }

    private fun validateEvent(event: ClinicalEvent) {
        when (event.type) {
            ClinicalEventType.DOSE ->
                if (event.dose == null) badRequest("Un evento DOSE requiere el objeto dose")
            else -> Unit
        }
        event.assessment?.let {
            if (it.painEva !in 0..10) badRequest("painEva debe estar entre 0 y 10")
            if (it.anxiety !in 1..5) badRequest("anxiety debe estar entre 1 y 5")
        }
    }

    private fun readableSession(principal: CurrentPrincipal, id: UUID): SessionEntity {
        val session = sessions.findById(id).orElseThrow { notFound() }
        val allowed = when (principal.role) {
            Role.ADMIN -> true
            Role.PACIENTE -> session.patientId == principal.userId
            Role.MEDICO -> sessions.isAssigned(principal.userId, session.patientId)
        }
        if (!allowed) throw forbidden()
        return session
    }

    private fun ownedSession(principal: CurrentPrincipal, id: UUID): SessionEntity {
        requirePatient(principal)
        val session = sessions.findById(id).orElseThrow { notFound() }
        if (session.patientId != principal.userId) throw forbidden()
        return session
    }

    private fun requirePatient(principal: CurrentPrincipal) {
        if (principal.role != Role.PACIENTE) throw forbidden()
    }

    private fun parseUuid(value: String): UUID =
        try {
            UUID.fromString(value)
        } catch (ex: IllegalArgumentException) {
            badRequest("Identificador inválido: $value")
        }

    private fun parseInstant(value: String, field: String): Instant =
        try {
            Instant.parse(value)
        } catch (ex: DateTimeParseException) {
            badRequest("Fecha inválida en $field")
        }

    private fun notFound() = ResponseStatusException(HttpStatus.NOT_FOUND, "Sesión no encontrada")

    private fun forbidden() = ResponseStatusException(HttpStatus.FORBIDDEN, "Sin permisos para este recurso")

    private fun badRequest(message: String): Nothing =
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, message)
}

private fun Measurement.toEntity(sessionId: UUID) = MeasurementEntity(
    sessionId = sessionId,
    recordedAt = Instant.parse(recordedAt),
    bpm = bpm,
    ibiMs = ibiMs,
)
