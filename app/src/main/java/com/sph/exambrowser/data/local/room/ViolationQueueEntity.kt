package com.sph.exambrowser.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "violation_queue")
data class ViolationQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val violationId: String,
    val studentSessionIdentifier: String,
    val examId: String,
    val courseId: String,
    val type: String,
    val severity: String,
    val message: String,
    val timestamp: String,
    val currentUrl: String,
    val synced: Boolean = false,
)
