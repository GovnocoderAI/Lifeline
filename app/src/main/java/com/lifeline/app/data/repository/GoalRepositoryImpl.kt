package com.lifeline.app.data.repository

import com.lifeline.app.data.local.dao.GoalDao
import com.lifeline.app.data.mapper.toDomain
import com.lifeline.app.data.mapper.toEntity
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.repository.GoalRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val dao: GoalDao
) : GoalRepository {
    override fun observeAll(): Flow<List<Goal>> =
        dao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeActive(): Flow<List<Goal>> =
        dao.observeActive().map { entities -> entities.map { it.toDomain() } }

    override fun observeForCategory(categoryId: Long): Flow<List<Goal>> =
        dao.observeForCategory(categoryId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: Long): Goal? = dao.getById(id)?.toDomain()

    override suspend fun upsert(goal: Goal): Long = dao.upsert(goal.toEntity())

    override suspend fun setActive(
        id: Long,
        active: Boolean
    ) = dao.setActive(id, active)

    override suspend fun delete(id: Long) = dao.deleteById(id)
}
