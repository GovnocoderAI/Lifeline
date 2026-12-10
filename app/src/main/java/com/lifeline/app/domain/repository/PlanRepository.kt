package com.lifeline.app.domain.repository

import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface PlanRepository {
    fun observeForDate(date: LocalDate): Flow<List<PlannedItem>>

    fun observeBetween(
        from: LocalDate,
        to: LocalDate
    ): Flow<List<PlannedItem>>

    suspend fun getById(id: Long): PlannedItem?

    suspend fun upsert(item: PlannedItem): Long

    suspend fun updateStatus(
        id: Long,
        status: PlanStatus
    )

    suspend fun delete(id: Long)
}
