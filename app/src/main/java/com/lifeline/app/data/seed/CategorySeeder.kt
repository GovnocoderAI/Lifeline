package com.lifeline.app.data.seed

import android.content.Context
import com.lifeline.app.R
import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.model.CategoryType
import com.lifeline.app.domain.repository.CategoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Seeds the four default categories the first time the database is opened.
 */
@Singleton
class CategorySeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val categoryRepository: CategoryRepository
) {
    suspend fun seedDefaultsIfEmpty() {
        if (categoryRepository.count() > 0) return
        defaultCategories().forEach { categoryRepository.upsert(it) }
    }

    private fun defaultCategories(): List<Category> =
        listOf(
            Category(
                name = context.getString(R.string.category_sleep),
                icon = "bedtime",
                color = 0xFF6C63FF.toInt(),
                type = CategoryType.SLEEP,
                sortOrder = 0
            ),
            Category(
                name = context.getString(R.string.category_food),
                icon = "restaurant",
                color = 0xFFFF8A3D.toInt(),
                type = CategoryType.FOOD,
                sortOrder = 1
            ),
            Category(
                name = context.getString(R.string.category_workout),
                icon = "fitness_center",
                color = 0xFFE5484D.toInt(),
                type = CategoryType.WORKOUT,
                sortOrder = 2
            ),
            Category(
                name = context.getString(R.string.category_study),
                icon = "menu_book",
                color = 0xFF2E90FA.toInt(),
                type = CategoryType.STUDY,
                sortOrder = 3
            )
        )
}
