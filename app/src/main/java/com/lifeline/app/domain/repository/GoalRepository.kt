package com.lifeline.app.domain.repository

import com.lifeline.app.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun observeAll(): Flow<List<Goal>>

    fun observeActive(): Flow<List<Goal>>

    fun observeForCategory(categoryId: Long): Flow<List<Goal>>

    suspend fun getById(id: Long): Goal?

    suspend fun upsert(goal: Goal): Long

    suspend fun setActive(
        id: Long,
        active: Boolean
    )

    suspend fun delete(id: Long)
}
