package com.vitalis.mobile.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vitalis.model.AdministrationRoute
import com.vitalis.model.ClinicalEventType
import com.vitalis.model.DataSource
import com.vitalis.model.SessionStatus

enum class SessionSyncState { SYNCED, PENDING_CREATE, PENDING_FINISH }

enum class EventSyncState { SYNCED, PENDING }

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val startedAt: String,
    val endedAt: String?,
    val status: SessionStatus,
    val source: DataSource,
    val syncState: SessionSyncState,
)

@Entity(
    tableName = "clinical_events",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId")],
)
data class ClinicalEventEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val patientId: String,
    val timestamp: String,
    val type: ClinicalEventType,
    val doseCompound: String?,
    val doseMg: Double?,
    val doseRoute: AdministrationRoute?,
    val painEva: Int?,
    val anxiety: Int?,
    val mood: String?,
    val notes: String?,
    val syncState: EventSyncState,
)
