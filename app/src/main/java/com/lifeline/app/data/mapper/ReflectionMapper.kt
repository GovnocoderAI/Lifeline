package com.lifeline.app.data.mapper

import com.lifeline.app.data.local.entity.ReflectionEntity
import com.lifeline.app.domain.model.Reflection

fun ReflectionEntity.toDomain(): Reflection =
    Reflection(
        id = id,
        date = date,
        wentWell = wentWell,
        toImprove = toImprove,
        dayScore = dayScore,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

fun Reflection.toEntity(): ReflectionEntity =
    ReflectionEntity(
        id = id,
        date = date,
        wentWell = wentWell,
        toImprove = toImprove,
        dayScore = dayScore,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
