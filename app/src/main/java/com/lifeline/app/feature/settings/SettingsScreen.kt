package com.lifeline.app.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.TimeField
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.core.settings.LocalAppSettings
import com.lifeline.app.domain.model.AppSettings
import com.lifeline.app.domain.model.ReminderSetting
import com.lifeline.app.domain.model.ThemeMode
import java.time.DayOfWeek
import java.time.LocalTime

@Composable
fun SettingsScreen(
    onOpenCategories: () -> Unit,
    onOpenReflection: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val use24Hour = LocalAppSettings.current.use24HourFormat

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item { AppearanceCard(settings = settings, viewModel = viewModel) }
        item { RemindersCard(settings = settings, use24Hour = use24Hour, viewModel = viewModel) }
        item {
            NavigationCard(
                title = stringResource(R.string.categories_title),
                subtitle = stringResource(R.string.settings_categories_hint),
                onClick = onOpenCategories
            )
        }
        item {
            NavigationCard(
                title = stringResource(R.string.reflection_title),
                subtitle = stringResource(R.string.settings_reflection_hint),
                onClick = onOpenReflection
            )
        }
    }
}

@Composable
private fun AppearanceCard(settings: AppSettings, viewModel: SettingsViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.settings_appearance),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.settings_theme),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(stringResource(mode.labelRes())) }
                    )
                }
            }
            SwitchRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = settings.dynamicColor,
                onCheckedChange = viewModel::setDynamicColor
            )
            Text(
                text = stringResource(R.string.settings_first_day),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                FilterChip(
                    selected = settings.firstDayOfWeek == DayOfWeek.MONDAY,
                    onClick = { viewModel.setFirstDayOfWeek(DayOfWeek.MONDAY) },
                    label = { Text(stringResource(R.string.settings_monday)) }
                )
                FilterChip(
                    selected = settings.firstDayOfWeek == DayOfWeek.SUNDAY,
                    onClick = { viewModel.setFirstDayOfWeek(DayOfWeek.SUNDAY) },
                    label = { Text(stringResource(R.string.settings_sunday)) }
                )
            }
            SwitchRow(
                label = stringResource(R.string.settings_use_24h),
                checked = settings.use24HourFormat,
                onCheckedChange = viewModel::setUse24HourFormat
            )
        }
    }
}

@Composable
private fun RemindersCard(
    settings: AppSettings,
    use24Hour: Boolean,
    viewModel: SettingsViewModel
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.settings_reminders),
                style = MaterialTheme.typography.titleMedium
            )
            ReminderRow(
                titleRes = R.string.settings_reminder_sleep,
                setting = settings.sleepReminder,
                use24Hour = use24Hour,
                onEnabled = viewModel::setSleepEnabled,
                onTime = viewModel::setSleepTime
            )
            ReminderRow(
                titleRes = R.string.settings_reminder_reflection,
                setting = settings.reflectionReminder,
                use24Hour = use24Hour,
                onEnabled = viewModel::setReflectionEnabled,
                onTime = viewModel::setReflectionTime
            )
            ReminderRow(
                titleRes = R.string.settings_reminder_plans,
                setting = settings.planReminder,
                use24Hour = use24Hour,
                onEnabled = viewModel::setPlanEnabled,
                onTime = viewModel::setPlanTime
            )
        }
    }
}

@Composable
private fun ReminderRow(
    @StringRes titleRes: Int,
    setting: ReminderSetting,
    use24Hour: Boolean,
    onEnabled: (Boolean) -> Unit,
    onTime: (LocalTime) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        TimeField(
            label = stringResource(titleRes),
            time = setting.time,
            onTimeChange = onTime,
            modifier = Modifier.weight(1f),
            use24Hour = use24Hour
        )
        Switch(checked = setting.enabled, onCheckedChange = onEnabled)
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun NavigationCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}
