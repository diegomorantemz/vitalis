package com.vitalis.backend.simulation

import com.vitalis.backend.session.ClinicalEventEntity
import com.vitalis.backend.session.ClinicalEventRepository
import com.vitalis.backend.session.MeasurementBatchEntity
import com.vitalis.backend.session.MeasurementBatchRepository
import com.vitalis.backend.session.MeasurementEntity
import com.vitalis.backend.session.MeasurementRepository
import com.vitalis.backend.session.SessionEntity
import com.vitalis.backend.session.SessionRepository
import com.vitalis.backend.session.toModel
import com.vitalis.backend.user.UserRepository
import com.vitalis.model.AdministrationRoute
import com.vitalis.model.ClinicalEventType
import com.vitalis.model.DataSource
import com.vitalis.model.Session
import com.vitalis.model.SessionStatus
import com.vitalis.model.SimulationRequest
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

@Service
class SimulationService(
    private val users: UserRepository,
    private val sessions: SessionRepository,
    private val measurements: MeasurementRepository,
    private val batches: MeasurementBatchRepository,
    private val events: ClinicalEventRepository,
) {

    @Transactional
    fun generate(request: SimulationRequest): Session {
        val email = request.patientEmail ?: DEFAULT_PATIENT_EMAIL
        val patient = users.findByEmail(email)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe paciente con email $email")
        val duration = request.durationSeconds.coerceIn(MIN_DURATION, MAX_DURATION)

        val sessionId = UUID.randomUUID()
        val end = Instant.now()
        val start = end.minus(duration.toLong(), ChronoUnit.SECONDS)
        val doseSecond = duration / 2

        val baseBpm = Random.nextDouble(70.0, 80.0)
        val dropBpm = Random.nextDouble(6.0, 9.0)

        val samples = (0 until duration).map { second ->
            val bpm = bpmAt(second, doseSecond, baseBpm, dropBpm)
            Sample(
                recordedAt = start.plusSeconds(second.toLong()),
                bpm = bpm,
                ibiMs = ibiForSecond(bpm),
            )
        }

        val session = sessions.save(
            SessionEntity(
                id = sessionId,
                patientId = patient.id,
                startedAt = start,
                endedAt = end,
                status = SessionStatus.FINISHED,
                source = DataSource.SIMULATED,
            ),
        )

        samples.chunked(BATCH_SIZE).forEachIndexed { index, chunk ->
            batches.save(MeasurementBatchEntity(sessionId = sessionId, batchSequence = index + 1, receivedAt = end))
            measurements.saveAll(
                chunk.map {
                    MeasurementEntity(
                        sessionId = sessionId,
                        recordedAt = it.recordedAt,
                        bpm = it.bpm,
                        ibiMs = it.ibiMs,
                    )
                },
            )
        }

        events.saveAll(
            listOf(
                symptom(sessionId, patient.id, start, painEva = 6, anxiety = 4, mood = "ANSIOSO", notes = "Inicio de sesión"),
                doseEvent(sessionId, patient.id, start.plusSeconds(doseSecond.toLong())),
                symptom(sessionId, patient.id, end, painEva = 3, anxiety = 2, mood = "RELAJADO", notes = "Final de sesión"),
            ),
        )

        return session.toModel()
    }

    private fun bpmAt(second: Int, doseSecond: Int, base: Double, drop: Double): Double {
        val respiratory = 2.5 * sin(2 * PI * second / RESPIRATORY_PERIOD_S)
        val noise = gaussian() * 0.8
        val pharmacological = if (second > doseSecond) {
            drop * (1 - exp(-(second - doseSecond) / DOSE_TIME_CONSTANT_S))
        } else {
            0.0
        }
        val value = (base + respiratory + noise - pharmacological).coerceIn(45.0, 140.0)
        return (value * 10).roundToInt() / 10.0
    }

    private fun ibiForSecond(bpm: Double): List<Int> {
        val meanIbi = 60000.0 / bpm
        val intervals = mutableListOf<Int>()
        var elapsed = 0
        while (elapsed < 1000) {
            val ibi = (meanIbi + gaussian() * 25).roundToInt().coerceIn(300, 1500)
            intervals += ibi
            elapsed += ibi
        }
        return intervals
    }

    private fun gaussian(): Double {
        // Aproximación de la normal estándar (suma de uniformes), suficiente para datos sintéticos
        val u = Random.nextDouble() + Random.nextDouble() + Random.nextDouble() - 1.5
        return u * sqrt(2.0)
    }

    private fun symptom(
        sessionId: UUID,
        patientId: UUID,
        at: Instant,
        painEva: Int,
        anxiety: Int,
        mood: String,
        notes: String,
    ) = ClinicalEventEntity(
        id = UUID.randomUUID(),
        sessionId = sessionId,
        patientId = patientId,
        occurredAt = at,
        type = ClinicalEventType.SYMPTOM,
        painEva = painEva,
        anxiety = anxiety,
        mood = mood,
        notes = notes,
    )

    private fun doseEvent(sessionId: UUID, patientId: UUID, at: Instant) = ClinicalEventEntity(
        id = UUID.randomUUID(),
        sessionId = sessionId,
        patientId = patientId,
        occurredAt = at,
        type = ClinicalEventType.DOSE,
        doseCompound = "CBD:THC 10:1",
        doseMg = 25.0,
        doseRoute = AdministrationRoute.SUBLINGUAL,
    )

    private data class Sample(val recordedAt: Instant, val bpm: Double, val ibiMs: List<Int>)

    companion object {
        const val DEFAULT_PATIENT_EMAIL = "paciente@vitalis.local"
        private const val MIN_DURATION = 60
        private const val MAX_DURATION = 3600
        private const val BATCH_SIZE = 60
        private const val RESPIRATORY_PERIOD_S = 120.0
        private const val DOSE_TIME_CONSTANT_S = 240.0
    }
}
