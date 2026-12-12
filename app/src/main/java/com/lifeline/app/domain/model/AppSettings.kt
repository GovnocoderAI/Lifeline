package com.lifeline.app.domain.model

import java.time.DayOfWeek
import java.time.LocalTime

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class ReminderSetting(
    val enabled: Boolean = false,
    val time: LocalTime = LocalTime.of(22, 0)
)

data class AppSettings(
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val use24HourFormat: Boolean = true,
    val sleepReminder: ReminderSetting = ReminderSetting(false, LocalTime.of(23, 0)),
    val reflectionReminder: ReminderSetting = ReminderSetting(false, LocalTime.of(21, 0)),
    val planReminder: ReminderSetting = ReminderSetting(false, LocalTime.of(8, 0))
)
