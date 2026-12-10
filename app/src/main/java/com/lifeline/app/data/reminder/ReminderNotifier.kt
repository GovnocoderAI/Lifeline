package com.lifeline.app.data.reminder

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lifeline.app.MainActivity
import com.lifeline.app.R

object ReminderNotifier {

    private const val CHANNEL_ID = "reminders"
    private const val BASE_NOTIFICATION_ID = 2000

    @SuppressLint("MissingPermission")
    fun show(context: Context, type: ReminderType) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureChannel(context)

        val text = when (type) {
            ReminderType.SLEEP -> R.string.reminder_sleep_text
            ReminderType.REFLECTION -> R.string.reminder_reflection_text
            ReminderType.PLANS -> R.string.reminder_plans_text
        }
        val title = when (type) {
            ReminderType.SLEEP -> R.string.reminder_sleep_title
            ReminderType.REFLECTION -> R.string.reminder_reflection_title
            ReminderType.PLANS -> R.string.reminder_plans_title
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            type.ordinal,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(context.getString(title))
            .setContentText(context.getString(text))
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(BASE_NOTIFICATION_ID + type.ordinal, notification)
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
        }
        manager.createNotificationChannel(channel)
    }
}
