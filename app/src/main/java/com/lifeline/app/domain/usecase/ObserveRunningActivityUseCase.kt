package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRunningActivityUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    operator fun invoke(): Flow<ActivityEntry?> = repository.observeRunning()
}
