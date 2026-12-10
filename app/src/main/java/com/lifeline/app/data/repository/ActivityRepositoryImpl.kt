package com.lifeline.app.data.repository

import com.lifeline.app.data.local.dao.ActivityDao
import com.lifeline.app.data.mapper.toDomain
import com.lifeline.app.data.mapper.toEntity
import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ActivityRepositoryImpl @Inject constructor(
    private val dao: ActivityDao
) : ActivityRepository {
    override fun observeAll(): Flow<List<ActivityEntry>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeBetween(
        start: Instant,
        end: Instant
    ): Flow<List<ActivityEntry>> = dao.observeBetween(start, end).map { entities -> entities.map { it.toDomain() } }

    override fun observeRunning(): Flow<ActivityEntry?> = dao.observeRunning().map { entity -> entity?.toDomain() }

    override suspend fun getById(id: Long): ActivityEntry? = dao.getById(id)?.toDomain()

    override suspend fun findOverlapping(
        start: Instant,
        end: Instant,
        excludeId: Long
    ): List<ActivityEntry> = dao.findOverlapping(start, end, excludeId).map { it.toDomain() }

    override suspend fun insert(entry: ActivityEntry): Long = dao.insert(entry.toEntity())

    override suspend fun update(entry: ActivityEntry) = dao.update(entry.toEntity())

    override suspend fun delete(id: Long) = dao.deleteById(id)

    override suspend fun stop(
        id: Long,
        endTime: Instant
    ) = dao.setEndTime(id, endTime)
}
