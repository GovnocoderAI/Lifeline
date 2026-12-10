package com.lifeline.app.core.settings

import androidx.compose.runtime.staticCompositionLocalOf
import com.lifeline.app.domain.model.AppSettings

/**
 * Provides the current [AppSettings] to the compose tree so formatting preferences
 * (first day of week, 24-hour clock) can be read anywhere without threading them through.
 */
val LocalAppSettings = staticCompositionLocalOf { AppSettings() }
