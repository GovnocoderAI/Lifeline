package com.lifeline.app.data.timer

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.lifeline.app.MainActivity
import com.lifeline.app.R
import com.lifeline.app.domain.repository.ActivityRepository
import com.lifeline.app.domain.repository.CategoryRepository
import com.lifeline.app.domain.usecase.StopActivityUseCase
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Foreground service that keeps the running activity alive (and visible) even when the
 * app is in the background or has been swiped away. The source of truth is the persisted
 * running entry; the notification uses a live chronometer.
 */
@AndroidEntryPoint
class TimerService : Service() {

    @Inject
    lateinit var activityRepository: ActivityRepository

    @Inject
    lateinit var categoryRepository: CategoryRepository

    @Inject
    lateinit var stopActivityUseCase: StopActivityUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var runningJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = when (intent?.action) {
        ACTION_STOP -> {
            serviceScope.launch {
                stopActivityUseCase(Instant.now())
                stopForegroundCompat()
                stopSelf()
            }
            START_NOT_STICKY
        }

        else -> {
            startForeground(
                NOTIFICATION_ID,
                buildNotification(getString(R.string.timer_notification_title), null)
            )
            observeRunning()
            START_STICKY
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        runningJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun observeRunning() {
        runningJob?.cancel()
        runningJob = serviceScope.launch {
            activityRepository.observeRunning().collectLatest { entry ->
                if (entry == null) {
                    stopForegroundCompat()
                    stopSelf()
                } else {
                    val category = categoryRepository.getById(entry.categoryId)
                    val title = category?.name ?: getString(R.string.timer_notification_title)
                    if (canPostNotifications()) {
                        postRunningNotification(title, entry.startTime)
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun postRunningNotification(title: String, startTime: Instant) {
        NotificationManagerCompat.from(this).notify(
            NOTIFICATION_ID,
            buildNotification(title, startTime)
        )
    }

    private fun buildNotification(title: String, startTime: Instant?): Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(title)
            .setContentText(getString(R.string.timer_notification_text))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent())
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(0, getString(R.string.timer_notification_stop), stopIntent())

        if (startTime != null) {
            builder.setWhen(startTime.toEpochMilli())
            builder.setUsesChronometer(true)
            builder.setChronometerCountDown(false)
        }
        return builder.build()
    }

    private fun openAppIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(this, 0, intent, pendingFlags())
    }

    private fun stopIntent(): PendingIntent {
        val intent = Intent(this, TimerService::class.java).setAction(ACTION_STOP)
        return PendingIntent.getService(this, 1, intent, pendingFlags())
    }

    private fun pendingFlags(): Int =
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.timer_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.timer_channel_description)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun stopForegroundCompat() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    companion object {
        private const val CHANNEL_ID = "activity_timer"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_START = "com.lifeline.app.action.START_TIMER"
        private const val ACTION_STOP = "com.lifeline.app.action.STOP_TIMER"

        fun start(context: Context) {
            val intent = Intent(context, TimerService::class.java).setAction(ACTION_START)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, TimerService::class.java))
        }
    }
}
