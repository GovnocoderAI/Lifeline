package com.lifeline.app.data.widget

import com.lifeline.app.domain.repository.ActivityRepository
import com.lifeline.app.domain.repository.CategoryRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun activityRepository(): ActivityRepository
    fun categoryRepository(): CategoryRepository
}
