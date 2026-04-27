package com.sph.exambrowser.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ViolationQueueDao {
    @Query("SELECT * FROM violation_queue ORDER BY id DESC")
    fun observeAll(): Flow<List<ViolationQueueEntity>>

    @Query("SELECT * FROM violation_queue WHERE synced = 0 ORDER BY id ASC")
    suspend fun getUnsynced(): List<ViolationQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ViolationQueueEntity): Long

    @Query("UPDATE violation_queue SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)
}
