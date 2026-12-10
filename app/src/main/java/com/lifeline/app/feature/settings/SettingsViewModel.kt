package com.lifeline.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.data.reminder.ReminderScheduler
import com.lifeline.app.domain.model.AppSettings
import com.lifeline.app.domain.model.ThemeMode
import com.lifeline.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.observe()
        .onEach { reminderScheduler.sync(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    }

    fun setFirstDayOfWeek(day: DayOfWeek) {
        viewModelScope.launch { settingsRepository.setFirstDayOfWeek(day) }
    }

    fun setUse24HourFormat(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUse24HourFormat(enabled) }
    }

    fun setSleepEnabled(enabled: Boolean) {
        val current = settings.value.sleepReminder
        viewModelScope.launch { settingsRepository.setSleepReminder(enabled, current.time) }
    }

    fun setSleepTime(time: LocalTime) {
        val current = settings.value.sleepReminder
        viewModelScope.launch { settingsRepository.setSleepReminder(current.enabled, time) }
    }

    fun setReflectionEnabled(enabled: Boolean) {
        val current = settings.value.reflectionReminder
        viewModelScope.launch { settingsRepository.setReflectionReminder(enabled, current.time) }
    }

    fun setReflectionTime(time: LocalTime) {
        val current = settings.value.reflectionReminder
        viewModelScope.launch { settingsRepository.setReflectionReminder(current.enabled, time) }
    }

    fun setPlanEnabled(enabled: Boolean) {
        val current = settings.value.planReminder
        viewModelScope.launch { settingsRepository.setPlanReminder(enabled, current.time) }
    }

    fun setPlanTime(time: LocalTime) {
        val current = settings.value.planReminder
        viewModelScope.launch { settingsRepository.setPlanReminder(current.enabled, time) }
    }
}
