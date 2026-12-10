package com.lifeline.app.core.designsystem.category

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType

/**
 * Maps a category to a representative icon. Uses the type for the seeded categories and
 * falls back to a generic sparkle for custom ones.
 */
fun CategoryType.icon(): ImageVector = when (this) {
    CategoryType.SLEEP -> Icons.Filled.Bedtime
    CategoryType.FOOD -> Icons.Filled.Restaurant
    CategoryType.WORKOUT -> Icons.Filled.FitnessCenter
    CategoryType.STUDY -> Icons.Filled.MenuBook
    CategoryType.CUSTOM -> Icons.Filled.AutoAwesome
}

fun Category.icon(): ImageVector = type.icon()
