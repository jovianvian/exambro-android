package com.sph.exambrowser.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ViolationQueueEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun violationQueueDao(): ViolationQueueDao
}
