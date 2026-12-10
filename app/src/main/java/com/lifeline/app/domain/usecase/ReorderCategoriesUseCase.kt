package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.repository.CategoryRepository
import javax.inject.Inject

class ReorderCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(orderedIds: List<Long>) = repository.reorder(orderedIds)
}
