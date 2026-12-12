package com.lifeline.app.di

import com.lifeline.app.data.backup.BackupRepositoryImpl
import com.lifeline.app.data.repository.ActivityRepositoryImpl
import com.lifeline.app.data.repository.CategoryRepositoryImpl
import com.lifeline.app.data.repository.GoalRepositoryImpl
import com.lifeline.app.data.repository.PlanRepositoryImpl
import com.lifeline.app.data.repository.ReflectionRepositoryImpl
import com.lifeline.app.data.settings.SettingsRepositoryImpl
import com.lifeline.app.domain.repository.ActivityRepository
import com.lifeline.app.domain.repository.BackupRepository
import com.lifeline.app.domain.repository.CategoryRepository
import com.lifeline.app.domain.repository.GoalRepository
import com.lifeline.app.domain.repository.PlanRepository
import com.lifeline.app.domain.repository.ReflectionRepository
import com.lifeline.app.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindActivityRepository(impl: ActivityRepositoryImpl): ActivityRepository

    @Binds
    @Singleton
    abstract fun bindGoalRepository(impl: GoalRepositoryImpl): GoalRepository

    @Binds
    @Singleton
    abstract fun bindPlanRepository(impl: PlanRepositoryImpl): PlanRepository

    @Binds
    @Singleton
    abstract fun bindReflectionRepository(impl: ReflectionRepositoryImpl): ReflectionRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository
}
