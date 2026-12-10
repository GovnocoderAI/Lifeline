package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.repository.ActivityRepository
import javax.inject.Inject

class DeleteEntryUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}
