package com.lifeline.app.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeline.app.data.reminder.ReminderScheduler
import com.lifeline.app.domain.model.AppSettings
import com.lifeline.app.domain.model.ThemeMode
import com.lifeline.app.domain.repository.BackupRepository
import com.lifeline.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface SettingsEvent {
    data object ExportDone : SettingsEvent
    data object ImportDone : SettingsEvent
    data object DemoLoaded : SettingsEvent
    data object DataCleared : SettingsEvent
    data object Error : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.observe()
        .onEach { reminderScheduler.sync(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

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

    fun exportJson(uri: Uri) = runIo {
        writeText(uri, backupRepository.exportJson())
        _events.send(SettingsEvent.ExportDone)
    }

    fun exportCsv(uri: Uri) = runIo {
        writeText(uri, backupRepository.exportCsv())
        _events.send(SettingsEvent.ExportDone)
    }

    fun importJson(uri: Uri) = runIo {
        val text = readText(uri)
        backupRepository.importJson(text).getOrThrow()
        _events.send(SettingsEvent.ImportDone)
    }

    fun loadDemoData() = runIo {
        backupRepository.loadDemoData()
        _events.send(SettingsEvent.DemoLoaded)
    }

    fun clearUserData() = runIo {
        backupRepository.clearUserData()
        _events.send(SettingsEvent.DataCleared)
    }

    private fun runIo(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { withContext(Dispatchers.IO) { block() } }
                .onFailure { _events.send(SettingsEvent.Error) }
        }
    }

    private fun writeText(uri: Uri, text: String) {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(text) }
            ?: error("Unable to open output stream")
    }

    private fun readText(uri: Uri): String =
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Unable to open input stream")
}
