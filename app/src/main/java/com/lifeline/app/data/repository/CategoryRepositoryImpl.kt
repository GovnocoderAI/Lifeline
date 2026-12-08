package com.lifeline.app.data.repository

import com.lifeline.app.data.local.dao.CategoryDao
import com.lifeline.app.data.mapper.toDomain
import com.lifeline.app.data.mapper.toEntity
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {
    override fun observeAll(): Flow<List<Category>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeActive(): Flow<List<Category>> =
        dao.observeActive().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: Long): Category? = dao.getById(id)?.toDomain()

    override suspend fun count(): Int = dao.count()

    override suspend fun upsert(category: Category): Long = dao.upsert(category.toEntity())

    override suspend fun setArchived(
        id: Long,
        archived: Boolean
    ) = dao.setArchived(id, archived)

    override suspend fun delete(id: Long) = dao.deleteById(id)

    override suspend fun reorder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> dao.updateSortOrder(id, index) }
    }
}
