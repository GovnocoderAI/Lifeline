package com.lifeline.app.domain.repository

import com.lifeline.app.domain.model.AppSettings
import com.lifeline.app.domain.model.ThemeMode
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observe(): Flow<AppSettings>
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setFirstDayOfWeek(day: DayOfWeek)
    suspend fun setUse24HourFormat(enabled: Boolean)
    suspend fun setSleepReminder(enabled: Boolean, time: LocalTime)
    suspend fun setReflectionReminder(enabled: Boolean, time: LocalTime)
    suspend fun setPlanReminder(enabled: Boolean, time: LocalTime)
}
