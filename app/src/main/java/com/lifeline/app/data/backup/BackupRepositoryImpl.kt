package com.lifeline.app.data.backup

import android.content.Context
import androidx.room.withTransaction
import com.lifeline.app.R
import com.lifeline.app.core.serialization.LifelineJson
import com.lifeline.app.data.local.db.LifelineDatabase
import com.lifeline.app.data.local.entity.ActivityEntryEntity
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.data.local.entity.GoalEntity
import com.lifeline.app.data.local.entity.PlannedItemEntity
import com.lifeline.app.data.local.entity.ReflectionEntity
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.model.GoalMetric
import com.lifeline.app.domain.model.GoalPeriod
import com.lifeline.app.domain.model.PlanStatus
import com.lifeline.app.domain.model.RecurrenceRule
import com.lifeline.app.domain.repository.BackupRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.decodeFromString

@Singleton
class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: LifelineDatabase
) : BackupRepository {

    override suspend fun exportJson(): String {
        val dao = database.backupDao()
        val dto = BackupDto(
            exportedAtEpochMilli = System.currentTimeMillis(),
            categories = dao.getCategories().map { it.toDto() },
            entries = dao.getEntries().map { it.toDto() },
            goals = dao.getGoals().map { it.toDto() },
            plannedItems = dao.getPlannedItems().map { it.toDto() },
            reflections = dao.getReflections().map { it.toDto() }
        )
        return LifelineJson.encodeToString(BackupDto.serializer(), dto)
    }

    override suspend fun importJson(json: String): Result<Unit> = runCatching {
        val dto = LifelineJson.decodeFromString(BackupDto.serializer(), json)
        require(dto.version <= SUPPORTED_VERSION) { "Unsupported backup version" }
        database.withTransaction {
            val dao = database.backupDao()
            dao.deleteEntries()
            dao.deletePlannedItems()
            dao.deleteGoals()
            dao.deleteReflections()
            dao.deleteCategories()

            dao.insertCategories(dto.categories.map { it.toEntity() })
            dao.insertEntries(dto.entries.map { it.toEntity() })
            dao.insertGoals(dto.goals.map { it.toEntity() })
            dao.insertPlannedItems(dto.plannedItems.map { it.toEntity() })
            dao.insertReflections(dto.reflections.map { it.toEntity() })
        }
    }

    override suspend fun exportCsv(): String {
        val dao = database.backupDao()
        val categories = dao.getCategories().associateBy { it.id }
        val builder = StringBuilder()
        builder.append("id,category,start,end,duration_minutes,note,rating,energy,mood,tags\n")
        dao.getEntries().sortedBy { it.startTime }.forEach { entry ->
            val end = entry.endTime
            val minutes = end?.let {
                Duration.between(entry.startTime, it).toMinutes().coerceAtLeast(0).toString()
            }.orEmpty()
            val tags = runCatching {
                LifelineJson.decodeFromString<List<String>>(entry.tagsJson).joinToString(";")
            }.getOrDefault("")
            builder
                .append(csv(entry.id.toString())).append(',')
                .append(csv(categories[entry.categoryId]?.name.orEmpty())).append(',')
                .append(csv(entry.startTime.toString())).append(',')
                .append(csv(end?.toString().orEmpty())).append(',')
                .append(csv(minutes)).append(',')
                .append(csv(entry.note)).append(',')
                .append(csv(entry.rating?.toString().orEmpty())).append(',')
                .append(csv(entry.energy?.toString().orEmpty())).append(',')
                .append(csv(entry.mood?.toString().orEmpty())).append(',')
                .append(csv(tags))
                .append('\n')
        }
        return builder.toString()
    }

    override suspend fun loadDemoData() {
        database.withTransaction {
            val dao = database.backupDao()
            dao.deleteEntries()
            dao.deletePlannedItems()
            dao.deleteGoals()
            dao.deleteReflections()

            val categories = dao.getCategories().ifEmpty {
                val defaults = demoCategories()
                dao.insertCategories(defaults)
                defaults
            }
            val byType = categories.groupBy { it.type }
            fun category(type: CategoryType) = byType[type]?.firstOrNull()

            val sleep = category(CategoryType.SLEEP)
            val food = category(CategoryType.FOOD)
            val workout = category(CategoryType.WORKOUT)
            val study = category(CategoryType.STUDY)

            val zone = ZoneId.systemDefault()
            val today = LocalDate.now()
            val entries = mutableListOf<ActivityEntryEntity>()

            for (offset in 0 until 14) {
                val date = today.minusDays(offset.toLong())
                sleep?.let {
                    entries += demoEntry(
                        categoryId = it.id,
                        start = date.minusDays(1).atTime(23, 0),
                        minutes = 420L + (offset % 3) * 30,
                        rating = 4,
                        zone = zone
                    )
                }
                study?.let {
                    entries += demoEntry(
                        categoryId = it.id,
                        start = date.atTime(10, 0),
                        minutes = 45L + (offset % 3) * 15,
                        rating = 4,
                        zone = zone
                    )
                }
                if (offset % 2 == 0) {
                    workout?.let {
                        entries += demoEntry(
                            categoryId = it.id,
                            start = date.atTime(18, 0),
                            minutes = 40L,
                            rating = 5,
                            zone = zone
                        )
                    }
                }
                food?.let {
                    entries += demoEntry(
                        categoryId = it.id,
                        start = date.atTime(13, 0),
                        minutes = 20L + (offset % 4) * 5,
                        rating = 3,
                        zone = zone
                    )
                }
            }
            dao.insertEntries(entries)

            val now = Instant.now()
            dao.insertGoals(
                listOfNotNull(
                    study?.let {
                        GoalEntity(
                            categoryId = it.id,
                            metric = GoalMetric.DURATION,
                            target = 300,
                            period = GoalPeriod.WEEKLY,
                            isActive = true,
                            createdAt = now
                        )
                    },
                    workout?.let {
                        GoalEntity(
                            categoryId = it.id,
                            metric = GoalMetric.SESSIONS,
                            target = 3,
                            period = GoalPeriod.WEEKLY,
                            isActive = true,
                            createdAt = now
                        )
                    }
                )
            )

            val plans = listOfNotNull(
                study?.let {
                    PlannedItemEntity(
                        title = "Read a chapter",
                        categoryId = it.id,
                        date = today,
                        startTime = LocalTime.of(19, 0),
                        plannedDurationMinutes = 30,
                        checklistJson = "[]",
                        status = PlanStatus.PLANNED,
                        createdAt = now
                    )
                },
                workout?.let {
                    PlannedItemEntity(
                        title = "Evening workout",
                        categoryId = it.id,
                        date = today.plusDays(1),
                        startTime = LocalTime.of(18, 0),
                        plannedDurationMinutes = 45,
                        checklistJson = "[]",
                        status = PlanStatus.PLANNED,
                        createdAt = now
                    )
                }
            )
            dao.insertPlannedItems(plans)

            dao.insertReflections(
                listOf(
                    ReflectionEntity(
                        date = today.minusDays(1),
                        wentWell = "Good focus in the morning",
                        toImprove = "Go to bed earlier",
                        dayScore = 4,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            )
        }
    }

    override suspend fun clearUserData() {
        database.withTransaction {
            val dao = database.backupDao()
            dao.deleteEntries()
            dao.deletePlannedItems()
            dao.deleteGoals()
            dao.deleteReflections()
        }
    }

    private fun csv(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        val escaped = value.replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    private fun demoEntry(
        categoryId: Long,
        start: LocalDateTime,
        minutes: Long,
        rating: Int?,
        zone: ZoneId
    ) = ActivityEntryEntity(
        categoryId = categoryId,
        startTime = start.atZone(zone).toInstant(),
        endTime = start.plusMinutes(minutes).atZone(zone).toInstant(),
        rating = rating
    )

    private fun demoCategories(): List<CategoryEntity> {
        val now = Instant.now()
        return listOf(
            CategoryEntity(
                id = 1,
                name = context.getString(R.string.category_sleep),
                icon = "bedtime",
                color = 0xFF6C63FF.toInt(),
                type = CategoryType.SLEEP,
                sortOrder = 0,
                createdAt = now
            ),
            CategoryEntity(
                id = 2,
                name = context.getString(R.string.category_food),
                icon = "restaurant",
                color = 0xFFFF8A3D.toInt(),
                type = CategoryType.FOOD,
                sortOrder = 1,
                createdAt = now
            ),
            CategoryEntity(
                id = 3,
                name = context.getString(R.string.category_workout),
                icon = "fitness_center",
                color = 0xFFE5484D.toInt(),
                type = CategoryType.WORKOUT,
                sortOrder = 2,
                createdAt = now
            ),
            CategoryEntity(
                id = 4,
                name = context.getString(R.string.category_study),
                icon = "menu_book",
                color = 0xFF2E90FA.toInt(),
                type = CategoryType.STUDY,
                sortOrder = 3,
                createdAt = now
            )
        )
    }

    private companion object {
        const val SUPPORTED_VERSION = 1
    }
}

private fun CategoryEntity.toDto() = CategoryDto(
    id = id,
    name = name,
    icon = icon,
    color = color,
    type = type.name,
    isArchived = isArchived,
    sortOrder = sortOrder,
    createdAtEpochMilli = createdAt.toEpochMilli()
)

private fun CategoryDto.toEntity() = CategoryEntity(
    id = id,
    name = name,
    icon = icon,
    color = color,
    type = runCatching { CategoryType.valueOf(type) }.getOrDefault(CategoryType.CUSTOM),
    isArchived = isArchived,
    sortOrder = sortOrder,
    createdAt = Instant.ofEpochMilli(createdAtEpochMilli)
)

private fun ActivityEntryEntity.toDto() = EntryDto(
    id = id,
    categoryId = categoryId,
    startEpochMilli = startTime.toEpochMilli(),
    endEpochMilli = endTime?.toEpochMilli(),
    note = note,
    rating = rating,
    energy = energy,
    mood = mood,
    tagsJson = tagsJson,
    detailsJson = detailsJson
)

private fun EntryDto.toEntity() = ActivityEntryEntity(
    id = id,
    categoryId = categoryId,
    startTime = Instant.ofEpochMilli(startEpochMilli),
    endTime = endEpochMilli?.let { Instant.ofEpochMilli(it) },
    note = note,
    rating = rating,
    energy = energy,
    mood = mood,
    tagsJson = tagsJson,
    detailsJson = detailsJson
)

private fun GoalEntity.toDto() = GoalDto(
    id = id,
    categoryId = categoryId,
    metric = metric.name,
    target = target,
    period = period.name,
    isActive = isActive,
    createdAtEpochMilli = createdAt.toEpochMilli()
)

private fun GoalDto.toEntity() = GoalEntity(
    id = id,
    categoryId = categoryId,
    metric = runCatching { GoalMetric.valueOf(metric) }.getOrDefault(GoalMetric.COUNT),
    target = target,
    period = runCatching { GoalPeriod.valueOf(period) }.getOrDefault(GoalPeriod.DAILY),
    isActive = isActive,
    createdAt = Instant.ofEpochMilli(createdAtEpochMilli)
)

private fun PlannedItemEntity.toDto() = PlannedItemDto(
    id = id,
    title = title,
    categoryId = categoryId,
    dateEpochDay = date.toEpochDay(),
    startSecondOfDay = startTime?.toSecondOfDay(),
    plannedDurationMinutes = plannedDurationMinutes,
    checklistJson = checklistJson,
    status = status.name,
    linkedEntryId = linkedEntryId,
    recurrence = recurrence.name,
    createdAtEpochMilli = createdAt.toEpochMilli()
)

private fun PlannedItemDto.toEntity() = PlannedItemEntity(
    id = id,
    title = title,
    categoryId = categoryId,
    date = LocalDate.ofEpochDay(dateEpochDay),
    startTime = startSecondOfDay?.let { LocalTime.ofSecondOfDay(it.toLong()) },
    plannedDurationMinutes = plannedDurationMinutes,
    checklistJson = checklistJson,
    status = runCatching { PlanStatus.valueOf(status) }.getOrDefault(PlanStatus.PLANNED),
    linkedEntryId = linkedEntryId,
    recurrence = runCatching { RecurrenceRule.valueOf(recurrence) }.getOrDefault(RecurrenceRule.NONE),
    createdAt = Instant.ofEpochMilli(createdAtEpochMilli)
)

private fun ReflectionEntity.toDto() = ReflectionDto(
    id = id,
    dateEpochDay = date.toEpochDay(),
    wentWell = wentWell,
    toImprove = toImprove,
    dayScore = dayScore,
    createdAtEpochMilli = createdAt.toEpochMilli(),
    updatedAtEpochMilli = updatedAt.toEpochMilli()
)

private fun ReflectionDto.toEntity() = ReflectionEntity(
    id = id,
    date = LocalDate.ofEpochDay(dateEpochDay),
    wentWell = wentWell,
    toImprove = toImprove,
    dayScore = dayScore,
    createdAt = Instant.ofEpochMilli(createdAtEpochMilli),
    updatedAt = Instant.ofEpochMilli(updatedAtEpochMilli)
)
