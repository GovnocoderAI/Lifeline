package com.lifeline.app.data.timer

import android.content.Context
import com.lifeline.app.domain.usecase.StartActivityUseCase
import com.lifeline.app.domain.usecase.StopActivityUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates the persisted running entry with the foreground timer service.
 */
@Singleton
class TimerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val startActivity: StartActivityUseCase,
    private val stopActivity: StopActivityUseCase
) {
    suspend fun start(categoryId: Long): Long {
        val id = startActivity(categoryId, Instant.now())
        TimerService.start(context)
        return id
    }

    suspend fun stop() {
        stopActivity(Instant.now())
        TimerService.stop(context)
    }
}
