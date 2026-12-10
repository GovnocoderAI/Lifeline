package com.lifeline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeline.app.data.local.entity.PlannedItemEntity
import com.lifeline.app.domain.model.PlanStatus
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    @Query("SELECT * FROM planned_items WHERE date = :date ORDER BY startTime ASC, title ASC")
    fun observeForDate(date: LocalDate): Flow<List<PlannedItemEntity>>

    @Query(
        "SELECT * FROM planned_items WHERE date BETWEEN :from AND :to " +
            "ORDER BY date ASC, startTime ASC, title ASC"
    )
    fun observeBetween(
        from: LocalDate,
        to: LocalDate
    ): Flow<List<PlannedItemEntity>>

    @Query("SELECT * FROM planned_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PlannedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PlannedItemEntity): Long

    @Query("UPDATE planned_items SET status = :status WHERE id = :id")
    suspend fun updateStatus(
        id: Long,
        status: PlanStatus
    )

    @Query("DELETE FROM planned_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}
