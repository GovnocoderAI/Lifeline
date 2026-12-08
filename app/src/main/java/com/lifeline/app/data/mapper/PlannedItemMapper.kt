package com.lifeline.app.data.mapper

import com.lifeline.app.core.serialization.LifelineJson
import com.lifeline.app.data.local.entity.PlannedItemEntity
import com.lifeline.app.domain.model.PlannedItem
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

fun PlannedItemEntity.toDomain(): PlannedItem =
    PlannedItem(
        id = id,
        title = title,
        categoryId = categoryId,
        date = date,
        startTime = startTime,
        plannedDurationMinutes = plannedDurationMinutes,
        checklist =
        if (checklistJson.isBlank()) {
            emptyList()
        } else {
            LifelineJson.decodeFromString(checklistJson)
        },
        status = status,
        linkedEntryId = linkedEntryId,
        recurrence = recurrence,
        createdAt = createdAt
    )

fun PlannedItem.toEntity(): PlannedItemEntity =
    PlannedItemEntity(
        id = id,
        title = title,
        categoryId = categoryId,
        date = date,
        startTime = startTime,
        plannedDurationMinutes = plannedDurationMinutes,
        checklistJson = LifelineJson.encodeToString(checklist),
        status = status,
        linkedEntryId = linkedEntryId,
        recurrence = recurrence,
        createdAt = createdAt
    )
