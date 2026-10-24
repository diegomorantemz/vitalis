package com.vitalis.backend.session

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface SessionRepository : JpaRepository<SessionEntity, UUID> {

    fun findByPatientIdOrderByStartedAtDesc(patientId: UUID): List<SessionEntity>

    fun findAllByOrderByStartedAtDesc(): List<SessionEntity>

    @Query(
        nativeQuery = true,
        value = """
            SELECT s.* FROM sessions s
            JOIN doctor_patient dp ON dp.patient_id = s.patient_id
            WHERE dp.doctor_id = :doctorId
            ORDER BY s.started_at DESC
        """,
    )
    fun findForDoctor(@Param("doctorId") doctorId: UUID): List<SessionEntity>

    @Query(
        nativeQuery = true,
        value = "SELECT EXISTS (SELECT 1 FROM doctor_patient WHERE doctor_id = :doctorId AND patient_id = :patientId)",
    )
    fun isAssigned(@Param("doctorId") doctorId: UUID, @Param("patientId") patientId: UUID): Boolean
}

interface MeasurementRepository : JpaRepository<MeasurementEntity, Long> {
    fun findBySessionIdOrderByRecordedAtAsc(sessionId: UUID): List<MeasurementEntity>
}

interface MeasurementBatchRepository : JpaRepository<MeasurementBatchEntity, BatchKey>

interface ClinicalEventRepository : JpaRepository<ClinicalEventEntity, UUID> {
    fun findBySessionIdOrderByOccurredAtAsc(sessionId: UUID): List<ClinicalEventEntity>
}
