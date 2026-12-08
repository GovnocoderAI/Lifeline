package com.lifeline.app.domain.repository

import com.lifeline.app.domain.model.Reflection
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface ReflectionRepository {
    fun observeForDate(date: LocalDate): Flow<Reflection?>

    suspend fun getForDate(date: LocalDate): Reflection?

    suspend fun upsert(reflection: Reflection): Long

    suspend fun deleteForDate(date: LocalDate)
}
