package com.lifeline.app.domain.usecase

import com.lifeline.app.domain.model.ActivityEntry
import com.lifeline.app.domain.repository.ActivityRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Starts a new running activity. If another activity is already running it is stopped
 * at the same instant, so switching tasks never leaves two timers open.
 */
class StartActivityUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(
        categoryId: Long,
        startTime: Instant = Instant.now()
    ): Long {
        val running = repository.observeRunning().first()
        if (running != null) {
            if (startTime.isAfter(running.startTime)) {
                repository.stop(running.id, startTime)
            } else {
                repository.delete(running.id)
            }
        }
        return repository.insert(
            ActivityEntry(categoryId = categoryId, startTime = startTime)
        )
    }
}
