package com.lifeline.app.data.repository

import com.lifeline.app.data.local.dao.ReflectionDao
import com.lifeline.app.data.mapper.toDomain
import com.lifeline.app.data.mapper.toEntity
import com.lifeline.app.domain.model.Reflection
import com.lifeline.app.domain.repository.ReflectionRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ReflectionRepositoryImpl @Inject constructor(
    private val dao: ReflectionDao
) : ReflectionRepository {
    override fun observeForDate(date: LocalDate): Flow<Reflection?> =
        dao.observeForDate(date).map { entity -> entity?.toDomain() }

    override suspend fun getForDate(date: LocalDate): Reflection? = dao.getForDate(date)?.toDomain()

    override suspend fun upsert(reflection: Reflection): Long = dao.upsert(reflection.toEntity())

    override suspend fun deleteForDate(date: LocalDate) = dao.deleteForDate(date)
}
