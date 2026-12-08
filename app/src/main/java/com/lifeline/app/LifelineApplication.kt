package com.lifeline.app

import android.app.Application
import com.lifeline.app.core.di.ApplicationScope
import com.lifeline.app.data.seed.CategorySeeder
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltAndroidApp
class LifelineApplication : Application() {
    @Inject
    lateinit var categorySeeder: CategorySeeder

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            categorySeeder.seedDefaultsIfEmpty()
        }
    }
}
