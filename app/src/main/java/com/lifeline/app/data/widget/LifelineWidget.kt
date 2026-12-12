package com.lifeline.app.data.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lifeline.app.MainActivity
import com.lifeline.app.R
import com.lifeline.app.core.util.formatDuration
import dagger.hilt.android.EntryPointAccessors
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first

class LifelineWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val activityRepository = entryPoint.activityRepository()
        val categoryRepository = entryPoint.categoryRepository()

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val dayStart = today.atStartOfDay(zone).toInstant()
        val dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant()

        val running = activityRepository.observeRunning().first()
        val runningCategory = running?.let { categoryRepository.getById(it.categoryId) }
        val todayEntries = activityRepository.observeBetween(dayStart, dayEnd).first()
        val todayMinutes = todayEntries.sumOf { entry ->
            Duration.between(entry.startTime, entry.endTime ?: Instant.now())
                .toMinutes()
                .coerceAtLeast(0)
        }

        val runningText = runningCategory?.let {
            context.getString(R.string.widget_running, it.name)
        } ?: context.getString(R.string.widget_no_timer)
        val todayText = context.getString(
            R.string.widget_today,
            formatDuration(todayMinutes)
        )

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color.White))
                    .padding(16.dp)
                    .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
            ) {
                Text(
                    text = context.getString(R.string.widget_name),
                    style = TextStyle(
                        color = ColorProvider(Color.Black),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.height(8.dp))
                Text(
                    text = runningText,
                    style = TextStyle(
                        color = ColorProvider(Color.DarkGray),
                        fontSize = 14.sp
                    )
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = todayText,
                    style = TextStyle(
                        color = ColorProvider(Color.Black),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
