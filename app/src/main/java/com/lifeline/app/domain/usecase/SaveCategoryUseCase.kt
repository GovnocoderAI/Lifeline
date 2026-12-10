package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.repository.CategoryRepository
import javax.inject.Inject

class SaveCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): Long = repository.upsert(category)
}
