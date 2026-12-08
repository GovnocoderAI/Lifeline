package com.lifeline.app.data.mapper

import com.lifeline.app.core.serialization.LifelineJson
import com.lifeline.app.data.local.entity.ActivityEntryEntity
import com.lifeline.app.domain.model.ActivityDetails
import com.lifeline.app.domain.model.ActivityEntry
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

fun ActivityEntryEntity.toDomain(): ActivityEntry =
    ActivityEntry(
        id = id,
        categoryId = categoryId,
        startTime = startTime,
        endTime = endTime,
        note = note,
        rating = rating,
        energy = energy,
        mood = mood,
        tags = if (tagsJson.isBlank()) emptyList() else LifelineJson.decodeFromString(tagsJson),
        details = detailsJson?.let { LifelineJson.decodeFromString(ActivityDetails.serializer(), it) }
    )

fun ActivityEntry.toEntity(): ActivityEntryEntity =
    ActivityEntryEntity(
        id = id,
        categoryId = categoryId,
        startTime = startTime,
        endTime = endTime,
        note = note,
        rating = rating,
        energy = energy,
        mood = mood,
        tagsJson = LifelineJson.encodeToString(tags),
        detailsJson = details?.let { LifelineJson.encodeToString(ActivityDetails.serializer(), it) }
    )
