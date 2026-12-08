package com.lifeline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lifeline.app.data.local.entity.ReflectionEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections WHERE date = :date LIMIT 1")
    fun observeForDate(date: LocalDate): Flow<ReflectionEntity?>

    @Query("SELECT * FROM reflections WHERE date = :date LIMIT 1")
    suspend fun getForDate(date: LocalDate): ReflectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ReflectionEntity): Long

    @Query("DELETE FROM reflections WHERE date = :date")
    suspend fun deleteForDate(date: LocalDate)
}
