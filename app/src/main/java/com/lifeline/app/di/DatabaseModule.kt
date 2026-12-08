package com.lifeline.app.di

import android.content.Context
import androidx.room.Room
import com.lifeline.app.data.local.dao.ActivityDao
import com.lifeline.app.data.local.dao.CategoryDao
import com.lifeline.app.data.local.dao.GoalDao
import com.lifeline.app.data.local.dao.PlanDao
import com.lifeline.app.data.local.dao.ReflectionDao
import com.lifeline.app.data.local.db.LifelineDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): LifelineDatabase =
        Room
            .databaseBuilder(context, LifelineDatabase::class.java, LifelineDatabase.NAME)
            .build()

    @Provides
    fun provideCategoryDao(database: LifelineDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideActivityDao(database: LifelineDatabase): ActivityDao = database.activityDao()

    @Provides
    fun provideGoalDao(database: LifelineDatabase): GoalDao = database.goalDao()

    @Provides
    fun providePlanDao(database: LifelineDatabase): PlanDao = database.planDao()

    @Provides
    fun provideReflectionDao(database: LifelineDatabase): ReflectionDao = database.reflectionDao()
}
