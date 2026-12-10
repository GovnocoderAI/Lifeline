package com.lifeline.app.data.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.lifeline.app.core.util.nextOccurrenceInstant
import com.lifeline.app.domain.model.AppSettings
import com.lifeline.app.domain.model.ReminderSetting
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Schedules the daily reminders with WorkManager. Each enabled reminder is a unique periodic
 * work with an initial delay to the next occurrence of its time.
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun sync(settings: AppSettings) {
        schedule(ReminderType.SLEEP, settings.sleepReminder)
        schedule(ReminderType.REFLECTION, settings.reflectionReminder)
        schedule(ReminderType.PLANS, settings.planReminder)
    }

    fun schedule(type: ReminderType, reminder: ReminderSetting) {
        val workManager = WorkManager.getInstance(context)
        val name = uniqueName(type)
        if (!reminder.enabled) {
            workManager.cancelUniqueWork(name)
            return
        }

        val now = Instant.now()
        val next = nextOccurrenceInstant(reminder.time, now, ZoneId.systemDefault())
        val delayMillis = (next.toEpochMilli() - now.toEpochMilli()).coerceAtLeast(0)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_TYPE to type.name))
            .addTag(TAG)
            .build()

        workManager.enqueueUniquePeriodicWork(
            name,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request
        )
    }

    companion object {
        private const val TAG = "lifeline_reminders"

        fun uniqueName(type: ReminderType): String = "reminder_${type.name.lowercase()}"
    }
}
