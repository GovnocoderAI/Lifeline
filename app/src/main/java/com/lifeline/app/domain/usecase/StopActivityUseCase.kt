package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.repository.ActivityRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class StopActivityUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(endTime: Instant = Instant.now()) {
        val running = repository.observeRunning().first() ?: return
        val effectiveEnd = if (endTime.isAfter(running.startTime)) endTime else running.startTime
        repository.stop(running.id, effectiveEnd)
    }
}
