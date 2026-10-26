package com.vitalis.mobile.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    fun observe(id: String): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun get(id: String): SessionEntity?

    @Query("SELECT * FROM sessions WHERE syncState != 'SYNCED' ORDER BY startedAt ASC")
    suspend fun pending(): List<SessionEntity>

    @Query("SELECT COUNT(*) FROM sessions WHERE syncState != 'SYNCED'")
    fun observePendingCount(): Flow<Int>

    @Upsert
    suspend fun upsert(session: SessionEntity)

    @Upsert
    suspend fun upsertAll(sessions: List<SessionEntity>)
}

@Dao
interface ClinicalEventDao {

    @Query("SELECT * FROM clinical_events WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun observeForSession(sessionId: String): Flow<List<ClinicalEventEntity>>

    @Query("SELECT * FROM clinical_events WHERE syncState = 'PENDING' ORDER BY timestamp ASC")
    suspend fun pending(): List<ClinicalEventEntity>

    @Query("SELECT COUNT(*) FROM clinical_events WHERE syncState = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Upsert
    suspend fun upsert(event: ClinicalEventEntity)

    @Upsert
    suspend fun upsertAll(events: List<ClinicalEventEntity>)
}
