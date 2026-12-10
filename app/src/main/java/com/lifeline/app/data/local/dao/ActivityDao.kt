package com.lifeline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.lifeline.app.data.local.entity.ActivityEntryEntity
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_entries ORDER BY startTime DESC")
    fun observeAll(): Flow<List<ActivityEntryEntity>>

    @Query(
        "SELECT * FROM activity_entries " +
            "WHERE startTime >= :start AND startTime < :end ORDER BY startTime ASC"
    )
    fun observeBetween(
        start: Instant,
        end: Instant
    ): Flow<List<ActivityEntryEntity>>

    @Query("SELECT * FROM activity_entries WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    fun observeRunning(): Flow<ActivityEntryEntity?>

    @Query("SELECT * FROM activity_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ActivityEntryEntity?

    @Query(
        "SELECT * FROM activity_entries WHERE id != :excludeId AND startTime < :end " +
            "AND (endTime IS NULL OR endTime > :start) ORDER BY startTime ASC"
    )
    suspend fun findOverlapping(
        start: Instant,
        end: Instant,
        excludeId: Long
    ): List<ActivityEntryEntity>

    @Insert
    suspend fun insert(entity: ActivityEntryEntity): Long

    @Update
    suspend fun update(entity: ActivityEntryEntity)

    @Query("DELETE FROM activity_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE activity_entries SET endTime = :endTime WHERE id = :id")
    suspend fun setEndTime(
        id: Long,
        endTime: Instant
    )
}
