package com.lifeline.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lifeline.app.data.local.dao.ActivityDao
import com.lifeline.app.data.local.dao.BackupDao
import com.lifeline.app.data.local.dao.CategoryDao
import com.lifeline.app.data.local.dao.GoalDao
import com.lifeline.app.data.local.dao.PlanDao
import com.lifeline.app.data.local.dao.ReflectionDao
import com.lifeline.app.data.local.entity.ActivityEntryEntity
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.data.local.entity.GoalEntity
import com.lifeline.app.data.local.entity.PlannedItemEntity
import com.lifeline.app.data.local.entity.ReflectionEntity

@Database(
    entities = [
        CategoryEntity::class,
        ActivityEntryEntity::class,
        GoalEntity::class,
        PlannedItemEntity::class,
        ReflectionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class LifelineDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao

    abstract fun activityDao(): ActivityDao

    abstract fun goalDao(): GoalDao

    abstract fun planDao(): PlanDao

    abstract fun reflectionDao(): ReflectionDao

    abstract fun backupDao(): BackupDao

    companion object {
        const val NAME = "lifeline.db"
    }
}
