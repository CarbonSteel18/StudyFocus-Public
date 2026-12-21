package com.study.focus

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews

object StudyFocusWidgetUpdater {
    private const val TIMER_PREFS = "study_focus_timer"
    private const val SETTINGS_PREFS = "study_focus_settings"

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val timerIds = manager.getAppWidgetIds(ComponentName(context, StudyFocusTimerWidgetProvider::class.java))
        timerIds.forEach { id -> updateTimer(context, manager, id) }
        val clockIds = manager.getAppWidgetIds(ComponentName(context, StudyFocusClockWidgetProvider::class.java))
        clockIds.forEach { id -> updateClock(context, manager, id) }
    }

    fun scheduleUpdates(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, StudyFocusTimerWidgetProvider::class.java).setAction(ACTION_TICK)
        val pending = PendingIntent.getBroadcast(
            context, 8402, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextMinute = (System.currentTimeMillis() / 60_000L + 1L) * 60_000L
        alarm.setInexactRepeating(AlarmManager.RTC, nextMinute, 60_000L, pending)
    }

    private fun updateTimer(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.study_focus_timer_widget)
        val prefs = context.getSharedPreferences(TIMER_PREFS, Context.MODE_PRIVATE)
        val running = prefs.getBoolean("running", false)
        val endAt = prefs.getLong("end_at_millis", 0L)
        val remaining = if (running && endAt > 0L) {
            (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
        } else prefs.getLong("remaining_millis", 25L * 60_000L).coerceAtLeast(0L)
        val totalSeconds = remaining / 1000L
        val time = String.format(
            java.util.Locale.getDefault(), "%02d:%02d",
            totalSeconds / 60L, totalSeconds % 60L
        )
        val subject = prefs.getString("subject", "General") ?: "General"
        val duration = prefs.getInt("duration_minutes", 25).coerceIn(1, 180) * 60_000L

        if (running && remaining > 0L) {
            views.setChronometer(
                R.id.study_widget_timer,
                SystemClock.elapsedRealtime() + remaining,
                "%s",
                true
            )
            views.setChronometerCountDown(R.id.study_widget_timer, true)
        } else {
            views.setTextViewText(R.id.study_widget_timer, time)
            views.setChronometerCountDown(R.id.study_widget_timer, false)
        }
        views.setTextViewText(
            R.id.study_widget_timer_caption,
            when {
                running -> "FOCUSING · $subject"
                remaining == 0L -> "SESSION COMPLETE"
                remaining < duration -> "PAUSED · $subject"
                else -> "READY · $subject"
            }
        )
        applyWidgetTheme(
            context, views,
            listOf(R.id.study_widget_timer),
            listOf(R.id.study_widget_timer_caption)
        )
        setOpenAppIntent(context, views)
        manager.updateAppWidget(id, views)
    }

    private fun updateClock(context: Context, manager: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.study_focus_clock_widget)
        val prefs = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        val is24Hour = prefs.getBoolean("flip_clock_24_hour", true)
        val showSeconds = prefs.getBoolean("flip_clock_show_seconds", true)

        val hourPattern = if (is24Hour) "HH" else "hh"
        val periodPattern = if (is24Hour) "" else "a"
        views.setCharSequence(R.id.study_widget_clock_hours, "setFormat12Hour", hourPattern)
        views.setCharSequence(R.id.study_widget_clock_hours, "setFormat24Hour", hourPattern)
        views.setCharSequence(R.id.study_widget_clock_minutes, "setFormat12Hour", "mm")
        views.setCharSequence(R.id.study_widget_clock_minutes, "setFormat24Hour", "mm")
        views.setCharSequence(R.id.study_widget_clock_seconds, "setFormat12Hour", "ss")
        views.setCharSequence(R.id.study_widget_clock_seconds, "setFormat24Hour", "ss")
        views.setCharSequence(R.id.study_widget_clock_period, "setFormat12Hour", periodPattern)
        views.setCharSequence(R.id.study_widget_clock_period, "setFormat24Hour", periodPattern)
        views.setCharSequence(R.id.study_widget_clock_date, "setFormat12Hour", "EEEE, dd MMMM yyyy")
        views.setCharSequence(R.id.study_widget_clock_date, "setFormat24Hour", "EEEE, dd MMMM yyyy")
        views.setViewVisibility(
            R.id.study_widget_clock_seconds_group,
            if (showSeconds) android.view.View.VISIBLE else android.view.View.GONE
        )
        views.setViewVisibility(
            R.id.study_widget_clock_period,
            if (is24Hour) android.view.View.GONE else android.view.View.VISIBLE
        )
        applyWidgetTheme(
            context, views,
            listOf(
                R.id.study_widget_clock_hours,
                R.id.study_widget_clock_minutes,
                R.id.study_widget_clock_seconds
            ),
            listOf(R.id.study_widget_clock_date, R.id.study_widget_clock_period)
        )
        val dark = isDarkTheme(context)
        val tile = if (dark) R.drawable.study_widget_flip_tile_dark else R.drawable.study_widget_flip_tile_light
        listOf(
            R.id.study_widget_clock_hours,
            R.id.study_widget_clock_minutes,
            R.id.study_widget_clock_seconds
        ).forEach { views.setInt(it, "setBackgroundResource", tile) }
        setOpenAppIntent(context, views)
        manager.updateAppWidget(id, views)
    }

    private fun isDarkTheme(context: Context): Boolean {
        val settings = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        val mode = settings.getString("theme_mode", "Dark")
        val systemNight = (context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        return when (mode) {
            "Light" -> false
            "System" -> systemNight
            else -> true
        }
    }

    private fun applyWidgetTheme(
        context: Context,
        views: RemoteViews,
        foregroundIds: List<Int>,
        mutedIds: List<Int>
    ) {
        val dark = isDarkTheme(context)
        views.setInt(
            R.id.study_widget_root, "setBackgroundResource",
            if (dark) R.drawable.study_widget_surface_dark else R.drawable.study_widget_surface_light
        )
        val foreground = if (dark) 0xFFF0F1ED.toInt() else 0xFF252824.toInt()
        val muted = if (dark) 0xFFA5A5A5.toInt() else 0xFF73736F.toInt()
        foregroundIds.forEach { id -> views.setInt(id, "setTextColor", foreground) }
        mutedIds.forEach { id -> views.setInt(id, "setTextColor", muted) }
    }

    private fun setOpenAppIntent(context: Context, views: RemoteViews) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 8403, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.study_widget_root, pending)
    }

    const val ACTION_TICK = "com.study.focus.WIDGET_TICK"
}

class StudyFocusTimerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
        StudyFocusWidgetUpdater.updateAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == StudyFocusWidgetUpdater.ACTION_TICK) {
            StudyFocusWidgetUpdater.updateAll(context)
        }
    }

    override fun onEnabled(context: Context) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
    }
}

class StudyFocusClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
        StudyFocusWidgetUpdater.updateAll(context)
    }

    override fun onEnabled(context: Context) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
    }
}
