package com.lifeline.app

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.lifeline.app.core.di.ApplicationScope
import com.lifeline.app.data.reminder.ReminderScheduler
import com.lifeline.app.data.seed.CategorySeeder
import com.lifeline.app.data.widget.LifelineWidget
import com.lifeline.app.domain.repository.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltAndroidApp
class LifelineApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var categorySeeder: CategorySeeder

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            categorySeeder.seedDefaultsIfEmpty()
            reminderScheduler.sync(settingsRepository.observe().first())
            LifelineWidget().updateAll(this@LifelineApplication)
        }
    }
}
