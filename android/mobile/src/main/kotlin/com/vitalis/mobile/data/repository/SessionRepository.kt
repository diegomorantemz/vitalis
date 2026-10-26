package com.vitalis.mobile.data.repository

import com.vitalis.mobile.data.TokenStore
import com.vitalis.mobile.data.api.VitalisApi
import com.vitalis.mobile.data.local.ClinicalEventEntity
import com.vitalis.mobile.data.local.EventSyncState
import com.vitalis.mobile.data.local.SessionEntity
import com.vitalis.mobile.data.local.SessionSyncState
import com.vitalis.mobile.data.local.VitalisDatabase
import com.vitalis.mobile.data.local.toEntity
import com.vitalis.mobile.data.local.toModel
import com.vitalis.model.AdministrationRoute
import com.vitalis.model.ClinicalEvent
import com.vitalis.model.ClinicalEventType
import com.vitalis.model.CreateSessionRequest
import com.vitalis.model.DataSource
import com.vitalis.model.Dose
import com.vitalis.model.FinishSessionRequest
import com.vitalis.model.Measurement
import com.vitalis.model.Session
import com.vitalis.model.SessionStatus
import com.vitalis.model.SubjectiveAssessment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.time.Instant
import java.util.UUID

class SessionRepository(
    private val api: VitalisApi,
    private val tokenStore: TokenStore,
    private val database: VitalisDatabase,
) {

    private val sessionDao = database.sessionDao()
    private val eventDao = database.clinicalEventDao()

    fun observeSessions(): Flow<List<Session>> =
        sessionDao.observeAll().map { list -> list.map { it.toModel() } }

    fun observeSession(sessionId: String): Flow<SessionEntity?> = sessionDao.observe(sessionId)

    fun observeEvents(sessionId: String): Flow<List<ClinicalEvent>> =
        eventDao.observeForSession(sessionId).map { list -> list.map { it.toModel() } }

    fun observePendingCount(): Flow<Int> =
        combine(sessionDao.observePendingCount(), eventDao.observePendingCount()) { sessions, events ->
            sessions + events
        }

    suspend fun refreshSessionsFromServer() {
        val remote = api.sessions()
        val pendingIds = sessionDao.pending().map { it.id }.toSet()
        sessionDao.upsertAll(
            remote.filter { it.id !in pendingIds }.map { it.toEntity(SessionSyncState.SYNCED) },
        )
    }

    suspend fun refreshSessionDetail(sessionId: String): List<Measurement> {
        val detail = api.sessionDetail(sessionId)
        eventDao.upsertAll(detail.events.map { it.toEntity(EventSyncState.SYNCED) })
        return detail.measurements
    }

    suspend fun createSession(): String {
        val patientId = tokenStore.userId ?: error("Sesión no válida. Inicia sesión de nuevo.")
        val id = UUID.randomUUID().toString()
        sessionDao.upsert(
            SessionEntity(
                id = id,
                patientId = patientId,
                startedAt = Instant.now().toString(),
                endedAt = null,
                status = SessionStatus.ACTIVE,
                source = DataSource.REAL,
                syncState = SessionSyncState.PENDING_CREATE,
            ),
        )
        return id
    }

    suspend fun finishSession(sessionId: String) {
        val session = sessionDao.get(sessionId) ?: return
        val nextState = if (session.syncState == SessionSyncState.SYNCED) {
            SessionSyncState.PENDING_FINISH
        } else {
            session.syncState
        }
        sessionDao.upsert(
            session.copy(
                endedAt = Instant.now().toString(),
                status = SessionStatus.FINISHED,
                syncState = nextState,
            ),
        )
    }

    suspend fun addDose(sessionId: String, compound: String, doseMg: Double, route: AdministrationRoute) {
        addEvent(
            sessionId = sessionId,
            type = ClinicalEventType.DOSE,
            dose = Dose(compound = compound, doseMg = doseMg, route = route),
            assessment = null,
        )
    }

    suspend fun addAssessment(
        sessionId: String,
        painEva: Int,
        anxiety: Int,
        mood: String?,
        notes: String?,
    ) {
        addEvent(
            sessionId = sessionId,
            type = ClinicalEventType.SYMPTOM,
            dose = null,
            assessment = SubjectiveAssessment(painEva = painEva, anxiety = anxiety, mood = mood, notes = notes),
        )
    }

    private suspend fun addEvent(
        sessionId: String,
        type: ClinicalEventType,
        dose: Dose?,
        assessment: SubjectiveAssessment?,
    ) {
        val session = sessionDao.get(sessionId) ?: error("Sesión no encontrada")
        val event = ClinicalEvent(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            patientId = session.patientId,
            timestamp = Instant.now().toString(),
            type = type,
            dose = dose,
            assessment = assessment,
        )
        eventDao.upsert(event.toEntity(EventSyncState.PENDING))
    }

    /**
     * Sube sesiones y eventos pendientes. Devuelve true si todo quedó sincronizado.
     * Ante errores de red se detiene; ante errores HTTP deja el elemento pendiente.
     */
    suspend fun syncPending(): Boolean {
        var complete = true

        for (session in sessionDao.pending()) {
            try {
                if (session.syncState == SessionSyncState.PENDING_CREATE) {
                    api.createSession(CreateSessionRequest(id = session.id, startedAt = session.startedAt))
                }
                session.endedAt?.let { endedAt ->
                    if (session.status == SessionStatus.FINISHED) {
                        api.finishSession(session.id, FinishSessionRequest(endedAt = endedAt))
                    }
                }
                sessionDao.upsert(session.copy(syncState = SessionSyncState.SYNCED))
            } catch (ex: IOException) {
                return false
            } catch (ex: HttpException) {
                complete = false
            }
        }

        for (event in eventDao.pending()) {
            val session = sessionDao.get(event.sessionId)
            if (session == null || session.syncState == SessionSyncState.PENDING_CREATE) {
                complete = false
                continue
            }
            try {
                api.postEvent(event.sessionId, event.toModel())
                eventDao.upsert(event.copy(syncState = EventSyncState.SYNCED))
            } catch (ex: IOException) {
                return false
            } catch (ex: HttpException) {
                complete = false
            }
        }

        return complete
    }

    suspend fun clearLocalData() = withContext(Dispatchers.IO) {
        database.clearAllTables()
    }
}
