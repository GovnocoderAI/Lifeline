package com.lifeline.app.testutil

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.Goal
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.PlannedItem
import com.lifeline.app.domain.model.Reflection
import com.lifeline.app.domain.repository.ActivityRepository
import com.lifeline.app.domain.repository.CategoryRepository
import com.lifeline.app.domain.repository.GoalRepository
import com.lifeline.app.domain.repository.PlanRepository
import com.lifeline.app.domain.repository.ReflectionRepository
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private fun <T> normalizeIds(
    initial: List<T>,
    idOf: (T) -> Long,
    withId: (T, Long) -> T
): List<T> = initial.mapIndexed { index, item ->
    if (idOf(item) == 0L) withId(item, index + 1L) else item
}

class FakeActivityRepository(initial: List<ActivityEntry> = emptyList()) : ActivityRepository {
    private val normalized = normalizeIds(initial, { it.id }, { item, id -> item.copy(id = id) })
    private val entries = MutableStateFlow(normalized)
    private var nextId = (normalized.maxOfOrNull { it.id } ?: 0L) + 1

    val current: List<ActivityEntry> get() = entries.value

    override fun observeAll(): Flow<List<ActivityEntry>> =
        entries.map { list -> list.sortedByDescending { it.startTime } }

    override fun observeBetween(start: Instant, end: Instant): Flow<List<ActivityEntry>> =
        entries.map { list ->
            list.filter { !it.startTime.isBefore(start) && it.startTime.isBefore(end) }
                .sortedBy { it.startTime }
        }

    override fun observeRunning(): Flow<ActivityEntry?> =
        entries.map { list -> list.firstOrNull { it.endTime == null } }

    override suspend fun getById(id: Long): ActivityEntry? =
        entries.value.firstOrNull { it.id == id }

    override suspend fun findOverlapping(
        start: Instant,
        end: Instant,
        excludeId: Long
    ): List<ActivityEntry> = entries.value.filter {
        it.id != excludeId &&
            it.startTime.isBefore(end) &&
            (it.endTime == null || it.endTime.isAfter(start))
    }

    override suspend fun insert(entry: ActivityEntry): Long {
        val id = if (entry.id == 0L) nextId++ else entry.id
        entries.update { it + entry.copy(id = id) }
        return id
    }

    override suspend fun update(entry: ActivityEntry) {
        entries.update { list -> list.map { if (it.id == entry.id) entry else it } }
    }

    override suspend fun delete(id: Long) {
        entries.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun stop(id: Long, endTime: Instant) {
        entries.update { list ->
            list.map { if (it.id == id) it.copy(endTime = endTime) else it }
        }
    }
}

class FakeCategoryRepository(initial: List<Category> = emptyList()) : CategoryRepository {
    private val normalized = normalizeIds(initial, { it.id }, { item, id -> item.copy(id = id) })
    private val items = MutableStateFlow(normalized)
    private var nextId = (normalized.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeAll(): Flow<List<Category>> =
        items.map { list -> list.sortedBy { it.sortOrder } }

    override fun observeActive(): Flow<List<Category>> =
        items.map { list -> list.filter { !it.isArchived }.sortedBy { it.sortOrder } }

    override suspend fun getById(id: Long): Category? =
        items.value.firstOrNull { it.id == id }

    override suspend fun count(): Int = items.value.size

    override suspend fun upsert(category: Category): Long {
        val id = if (category.id == 0L) nextId++ else category.id
        items.update { list -> list.filterNot { it.id == id } + category.copy(id = id) }
        return id
    }

    override suspend fun setArchived(id: Long, archived: Boolean) {
        items.update { list -> list.map { if (it.id == id) it.copy(isArchived = archived) else it } }
    }

    override suspend fun delete(id: Long) {
        items.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun reorder(orderedIds: List<Long>) {
        items.update { list ->
            list.map { category -> category.copy(sortOrder = orderedIds.indexOf(category.id)) }
        }
    }
}

class FakePlanRepository(initial: List<PlannedItem> = emptyList()) : PlanRepository {
    private val normalized = normalizeIds(initial, { it.id }, { item, id -> item.copy(id = id) })
    private val items = MutableStateFlow(normalized)
    private var nextId = (normalized.maxOfOrNull { it.id } ?: 0L) + 1

    val current: List<PlannedItem> get() = items.value

    override fun observeForDate(date: LocalDate): Flow<List<PlannedItem>> =
        items.map { list ->
            list.filter { it.date == date }
                .sortedBy { it.startTime?.toSecondOfDay() ?: Int.MAX_VALUE }
        }

    override fun observeBetween(from: LocalDate, to: LocalDate): Flow<List<PlannedItem>> =
        items.map { list -> list.filter { !it.date.isBefore(from) && !it.date.isAfter(to) } }

    override suspend fun getById(id: Long): PlannedItem? =
        items.value.firstOrNull { it.id == id }

    override suspend fun upsert(item: PlannedItem): Long {
        val id = if (item.id == 0L) nextId++ else item.id
        items.update { list -> list.filterNot { it.id == id } + item.copy(id = id) }
        return id
    }

    override suspend fun updateStatus(id: Long, status: PlanStatus) {
        items.update { list -> list.map { if (it.id == id) it.copy(status = status) else it } }
    }

    override suspend fun delete(id: Long) {
        items.update { list -> list.filterNot { it.id == id } }
    }
}

class FakeGoalRepository(initial: List<Goal> = emptyList()) : GoalRepository {
    private val normalized = normalizeIds(initial, { it.id }, { item, id -> item.copy(id = id) })
    private val items = MutableStateFlow(normalized)
    private var nextId = (normalized.maxOfOrNull { it.id } ?: 0L) + 1

    val current: List<Goal> get() = items.value

    override fun observeAll(): Flow<List<Goal>> =
        items.map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeActive(): Flow<List<Goal>> =
        items.map { list -> list.filter { it.isActive } }

    override fun observeForCategory(categoryId: Long): Flow<List<Goal>> =
        items.map { list -> list.filter { it.categoryId == categoryId } }

    override suspend fun getById(id: Long): Goal? = items.value.firstOrNull { it.id == id }

    override suspend fun upsert(goal: Goal): Long {
        val id = if (goal.id == 0L) nextId++ else goal.id
        items.update { list -> list.filterNot { it.id == id } + goal.copy(id = id) }
        return id
    }

    override suspend fun setActive(id: Long, active: Boolean) {
        items.update { list -> list.map { if (it.id == id) it.copy(isActive = active) else it } }
    }

    override suspend fun delete(id: Long) {
        items.update { list -> list.filterNot { it.id == id } }
    }
}

class FakeReflectionRepository(initial: List<Reflection> = emptyList()) : ReflectionRepository {
    private val normalized = normalizeIds(initial, { it.id }, { item, id -> item.copy(id = id) })
    private val items = MutableStateFlow(normalized)
    private var nextId = (normalized.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeForDate(date: LocalDate): Flow<Reflection?> =
        items.map { list -> list.firstOrNull { it.date == date } }

    override suspend fun getForDate(date: LocalDate): Reflection? =
        items.value.firstOrNull { it.date == date }

    override suspend fun upsert(reflection: Reflection): Long {
        val id = if (reflection.id == 0L) nextId++ else reflection.id
        items.update { list -> list.filterNot { it.date == reflection.date } + reflection.copy(id = id) }
        return id
    }

    override suspend fun deleteForDate(date: LocalDate) {
        items.update { list -> list.filterNot { it.date == date } }
    }
}
