package com.lifeline.app.data.mapper

import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.domain.model.Category

fun CategoryEntity.toDomain(): Category =
    Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = type,
        isArchived = isArchived,
        sortOrder = sortOrder,
        createdAt = createdAt
    )

fun Category.toEntity(): CategoryEntity =
    CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = type,
        isArchived = isArchived,
        sortOrder = sortOrder,
        createdAt = createdAt
    )
