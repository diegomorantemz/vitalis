package com.vitalis.mobile.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SessionEntity::class, ClinicalEventEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class VitalisDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun clinicalEventDao(): ClinicalEventDao
}
