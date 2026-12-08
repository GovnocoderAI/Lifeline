package com.lifeline.app.data.mapper

import com.lifeline.app.data.local.entity.GoalEntity
import com.lifeline.app.domain.model.Goal

fun GoalEntity.toDomain(): Goal =
    Goal(
        id = id,
        categoryId = categoryId,
        metric = metric,
        target = target,
        period = period,
        isActive = isActive,
        createdAt = createdAt
    )

fun Goal.toEntity(): GoalEntity =
    GoalEntity(
        id = id,
        categoryId = categoryId,
        metric = metric,
        target = target,
        period = period,
        isActive = isActive,
        createdAt = createdAt
    )
