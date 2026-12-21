package com.study.focus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LiveStatusService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var mode = MODE_TIMER
    private var subject = "General"
    private var endAtMillis = 0L

    private val ticker = object : Runnable {
        override fun run() {
            StudyFocusWidgetUpdater.updateAll(this@LiveStatusService)
            if (mode == MODE_CLOCK) {
                notificationManager().notify(NOTIFICATION_ID, buildNotification())
            }
            handler.postDelayed(this, 60_000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TIMER -> {
                mode = MODE_TIMER
                subject = intent.getStringExtra(EXTRA_SUBJECT) ?: "General"
                endAtMillis = intent.getLongExtra(EXTRA_END_AT, 0L)
            }
            ACTION_START_CLOCK -> mode = MODE_CLOCK
            else -> {
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, 60_000L)
        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val openApp = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = android.app.PendingIntent.getActivity(
            this, 8401, openApp,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        val builder = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(contentIntent)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setShowWhen(true)
            .setSubText("StudyFocus")
        if (mode == MODE_TIMER) {
            builder.setContentTitle("Focus session · $subject")
                .setContentText("Your study session is in progress")
                .setWhen(endAtMillis)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        } else {
            val now = Date()
            builder.setContentTitle("StudyFocus · Flip Clock")
                .setContentText(SimpleDateFormat("EEE, dd MMM · HH:mm", Locale.getDefault()).format(now))
                .setWhen(System.currentTimeMillis())
                .setUsesChronometer(false)
        }
        return builder.build()
    }

    private fun notificationManager() =
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live Study Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing StudyFocus timer and clock status"
                setShowBadge(false)
            }
            notificationManager().createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "study_focus_live_status"
        private const val NOTIFICATION_ID = 8401
        private const val MODE_TIMER = "timer"
        private const val MODE_CLOCK = "clock"
        private const val ACTION_START_TIMER = "com.study.focus.action.START_TIMER"
        private const val ACTION_START_CLOCK = "com.study.focus.action.START_CLOCK"
        private const val EXTRA_SUBJECT = "subject"
        private const val EXTRA_END_AT = "end_at"

        private fun start(context: Context, intent: Intent) {
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent)
            else context.startService(intent)
        }

        fun startTimer(context: Context, subject: String, endAtMillis: Long) {
            val prefs = context.getSharedPreferences("study_focus_settings", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("live_timer_notification", false)) return
            if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) return
            start(context, Intent(context, LiveStatusService::class.java).apply {
                action = ACTION_START_TIMER
                putExtra(EXTRA_SUBJECT, subject)
                putExtra(EXTRA_END_AT, endAtMillis)
            })
        }

        fun startClock(context: Context) {
            val prefs = context.getSharedPreferences("study_focus_settings", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("live_clock_notification", false)) return
            if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) return
            start(context, Intent(context, LiveStatusService::class.java).apply {
                action = ACTION_START_CLOCK
            })
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, LiveStatusService::class.java))
        }

        fun refreshAfterTimer(context: Context) {
            val prefs = context.getSharedPreferences("study_focus_settings", Context.MODE_PRIVATE)
            if (prefs.getBoolean("live_clock_notification", false)) startClock(context)
            else stop(context)
        }
    }
}
