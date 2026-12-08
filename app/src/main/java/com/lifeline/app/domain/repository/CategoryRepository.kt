package com.lifeline.app.domain.repository

import com.lifeline.app.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>

    fun observeActive(): Flow<List<Category>>

    suspend fun getById(id: Long): Category?

    suspend fun count(): Int

    suspend fun upsert(category: Category): Long

    suspend fun setArchived(
        id: Long,
        archived: Boolean
    )

    suspend fun delete(id: Long)

    suspend fun reorder(orderedIds: List<Long>)
}
