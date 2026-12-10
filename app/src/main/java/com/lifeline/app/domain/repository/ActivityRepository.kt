package com.lifeline.app.domain.repository

import com.lifeline.app.domain.model.ActivityEntry
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {
    fun observeAll(): Flow<List<ActivityEntry>>

    fun observeBetween(
        start: Instant,
        end: Instant
    ): Flow<List<ActivityEntry>>

    fun observeRunning(): Flow<ActivityEntry?>

    suspend fun getById(id: Long): ActivityEntry?

    suspend fun findOverlapping(
        start: Instant,
        end: Instant,
        excludeId: Long = 0L
    ): List<ActivityEntry>

    suspend fun insert(entry: ActivityEntry): Long

    suspend fun update(entry: ActivityEntry)

    suspend fun delete(id: Long)

    suspend fun stop(
        id: Long,
        endTime: Instant
    )
}
