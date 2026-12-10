package com.lifeline.app.core.designsystem.category

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType

val CategoryIconOptions: List<String> = listOf(
    "sparkle",
    "work",
    "school",
    "music",
    "run",
    "coffee",
    "sports",
    "book",
    "restaurant",
    "fitness_center",
    "menu_book",
    "bedtime"
)

val CategoryColorPalette: List<Int> = listOf(
    0xFF6C63FF.toInt(),
    0xFFFF8A3D.toInt(),
    0xFFE5484D.toInt(),
    0xFF2E90FA.toInt(),
    0xFF2E7D5B.toInt(),
    0xFFE0A700.toInt(),
    0xFF9C27B0.toInt(),
    0xFF00897B.toInt(),
    0xFFF06292.toInt(),
    0xFF8E8E93.toInt()
)

fun iconForKey(key: String): ImageVector = when (key) {
    "bedtime" -> Icons.Filled.Bedtime
    "restaurant" -> Icons.Filled.Restaurant
    "fitness_center" -> Icons.Filled.FitnessCenter
    "menu_book", "book" -> Icons.Filled.MenuBook
    "work" -> Icons.Filled.Work
    "school" -> Icons.Filled.School
    "music" -> Icons.Filled.MusicNote
    "run" -> Icons.Filled.DirectionsRun
    "coffee" -> Icons.Filled.Coffee
    "sports" -> Icons.Filled.SportsSoccer
    else -> Icons.Filled.AutoAwesome
}

/**
 * Default icon per category type, used as a fallback when a category has no icon key.
 */
fun CategoryType.icon(): ImageVector = when (this) {
    CategoryType.SLEEP -> Icons.Filled.Bedtime
    CategoryType.FOOD -> Icons.Filled.Restaurant
    CategoryType.WORKOUT -> Icons.Filled.FitnessCenter
    CategoryType.STUDY -> Icons.Filled.MenuBook
    CategoryType.CUSTOM -> Icons.Filled.AutoAwesome
}

fun Category.icon(): ImageVector =
    if (icon.isBlank()) type.icon() else iconForKey(icon)
