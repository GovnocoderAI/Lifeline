package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.repository.CategoryRepository
import javax.inject.Inject

class SetCategoryArchivedUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(id: Long, archived: Boolean) = repository.setArchived(id, archived)
}
