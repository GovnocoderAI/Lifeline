package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.Category
import com.lifeline.app.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Category>> = repository.observeAll()
}
