package com.lifeline.app.data.repository

import com.lifeline.app.data.local.dao.PlanDao
import com.lifeline.app.data.mapper.toDomain
import com.lifeline.app.data.mapper.toEntity
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.repository.PlanRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class PlanRepositoryImpl @Inject constructor(
    private val dao: PlanDao
) : PlanRepository {
    override fun observeForDate(date: LocalDate): Flow<List<PlannedItem>> =
        dao.observeForDate(date).map { entities -> entities.map { it.toDomain() } }

    override fun observeBetween(
        from: LocalDate,
        to: LocalDate
    ): Flow<List<PlannedItem>> = dao.observeBetween(from, to).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: Long): PlannedItem? = dao.getById(id)?.toDomain()

    override suspend fun upsert(item: PlannedItem): Long = dao.upsert(item.toEntity())

    override suspend fun updateStatus(
        id: Long,
        status: PlanStatus
    ) = dao.updateStatus(id, status)

    override suspend fun delete(id: Long) = dao.deleteById(id)
}
