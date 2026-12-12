package com.lifeline.app.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lifeline.app.domain.model.AppSettings
import com.lifeline.app.domain.model.ReminderSetting
import com.lifeline.app.domain.model.ThemeMode
import com.lifeline.app.domain.repository.SettingsRepository
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override fun observe(): Flow<AppSettings> = dataStore.data.map { preferences ->
        AppSettings(
            onboardingCompleted = preferences[ONBOARDING_COMPLETED] ?: false,
            themeMode = preferences[THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            dynamicColor = preferences[DYNAMIC_COLOR] ?: true,
            firstDayOfWeek = preferences[FIRST_DAY_OF_WEEK]
                ?.let { runCatching { DayOfWeek.valueOf(it) }.getOrNull() }
                ?: DayOfWeek.MONDAY,
            use24HourFormat = preferences[USE_24_HOUR] ?: true,
            sleepReminder = ReminderSetting(
                enabled = preferences[SLEEP_ENABLED] ?: false,
                time = preferences[SLEEP_TIME].toLocalTimeOr(LocalTime.of(23, 0))
            ),
            reflectionReminder = ReminderSetting(
                enabled = preferences[REFLECTION_ENABLED] ?: false,
                time = preferences[REFLECTION_TIME].toLocalTimeOr(LocalTime.of(21, 0))
            ),
            planReminder = ReminderSetting(
                enabled = preferences[PLAN_ENABLED] ?: false,
                time = preferences[PLAN_TIME].toLocalTimeOr(LocalTime.of(8, 0))
            )
        )
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setFirstDayOfWeek(day: DayOfWeek) {
        dataStore.edit { it[FIRST_DAY_OF_WEEK] = day.name }
    }

    override suspend fun setUse24HourFormat(enabled: Boolean) {
        dataStore.edit { it[USE_24_HOUR] = enabled }
    }

    override suspend fun setSleepReminder(enabled: Boolean, time: LocalTime) {
        dataStore.edit {
            it[SLEEP_ENABLED] = enabled
            it[SLEEP_TIME] = time.toString()
        }
    }

    override suspend fun setReflectionReminder(enabled: Boolean, time: LocalTime) {
        dataStore.edit {
            it[REFLECTION_ENABLED] = enabled
            it[REFLECTION_TIME] = time.toString()
        }
    }

    override suspend fun setPlanReminder(enabled: Boolean, time: LocalTime) {
        dataStore.edit {
            it[PLAN_ENABLED] = enabled
            it[PLAN_TIME] = time.toString()
        }
    }

    private fun String?.toLocalTimeOr(fallback: LocalTime): LocalTime =
        this?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: fallback

    private companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val SLEEP_ENABLED = booleanPreferencesKey("sleep_reminder_enabled")
        val SLEEP_TIME = stringPreferencesKey("sleep_reminder_time")
        val REFLECTION_ENABLED = booleanPreferencesKey("reflection_reminder_enabled")
        val REFLECTION_TIME = stringPreferencesKey("reflection_reminder_time")
        val PLAN_ENABLED = booleanPreferencesKey("plan_reminder_enabled")
        val PLAN_TIME = stringPreferencesKey("plan_reminder_time")
    }
}
