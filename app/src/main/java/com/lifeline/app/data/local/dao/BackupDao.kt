package com.lifeline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeline.app.data.local.entity.ActivityEntryEntity
import com.lifeline.app.data.local.entity.CategoryEntity
import com.lifeline.app.data.local.entity.GoalEntity
import com.lifeline.app.data.local.entity.PlannedItemEntity
import com.lifeline.app.data.local.entity.ReflectionEntity

/**
 * Bulk reads/writes used for backup, import and demo data.
 */
@Dao
interface BackupDao {

    @Query("SELECT * FROM categories")
    suspend fun getCategories(): List<CategoryEntity>

    @Query("SELECT * FROM activity_entries")
    suspend fun getEntries(): List<ActivityEntryEntity>

    @Query("SELECT * FROM goals")
    suspend fun getGoals(): List<GoalEntity>

    @Query("SELECT * FROM planned_items")
    suspend fun getPlannedItems(): List<PlannedItemEntity>

    @Query("SELECT * FROM reflections")
    suspend fun getReflections(): List<ReflectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(items: List<ActivityEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(items: List<GoalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlannedItems(items: List<PlannedItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflections(items: List<ReflectionEntity>)

    @Query("DELETE FROM activity_entries")
    suspend fun deleteEntries()

    @Query("DELETE FROM goals")
    suspend fun deleteGoals()

    @Query("DELETE FROM planned_items")
    suspend fun deletePlannedItems()

    @Query("DELETE FROM reflections")
    suspend fun deleteReflections()

    @Query("DELETE FROM categories")
    suspend fun deleteCategories()
}
