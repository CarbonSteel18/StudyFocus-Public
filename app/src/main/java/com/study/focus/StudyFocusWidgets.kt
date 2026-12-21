package com.study.focus

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.RemoteViews

object StudyFocusWidgetUpdater {
    private const val TIMER_PREFS = "study_focus_timer"
    private const val SETTINGS_PREFS = "study_focus_settings"
    private const val WALLPAPER_WIDTH = 320
    private const val WALLPAPER_HEIGHT = 192
    private const val TAG = "StudyFocusWidgets"

    const val ACTION_TICK = "com.study.focus.WIDGET_TICK"
    const val ACTION_TIMER_PAUSE = "com.study.focus.WIDGET_TIMER_PAUSE"
    const val ACTION_TIMER_RESUME = "com.study.focus.WIDGET_TIMER_RESUME"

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

    private fun updateTimer(context: Context, manager: AppWidgetManager, id: Int, includeWallpaper: Boolean = true) {
        try {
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
        views.setTextViewText(
            R.id.study_widget_timer_action,
            when {
                running -> "PAUSE"
                remaining < duration && remaining > 0L -> "RESUME"
                else -> "START"
            }
        )
        setTimerActionIntent(context, views, if (running) ACTION_TIMER_PAUSE else ACTION_TIMER_RESUME)
        applyWidgetTheme(
            context, views,
            listOf(R.id.study_widget_timer),
            listOf(R.id.study_widget_timer_caption)
        )
        if (includeWallpaper) applyWallpaper(context, views)
        setOpenAppIntent(context, views)
        manager.updateAppWidget(id, views)
        } catch (error: Exception) {
            Log.e(TAG, "Timer widget update failed (wallpaper=$includeWallpaper)", error)
            if (includeWallpaper) updateTimer(context, manager, id, includeWallpaper = false)
        }
    }

    private fun updateClock(context: Context, manager: AppWidgetManager, id: Int, includeWallpaper: Boolean = true) {
        try {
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
            if (showSeconds) View.VISIBLE else View.GONE
        )
        views.setViewVisibility(
            R.id.study_widget_clock_period,
            if (is24Hour) View.GONE else View.VISIBLE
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
        if (includeWallpaper) applyWallpaper(context, views)
        setOpenAppIntent(context, views)
        manager.updateAppWidget(id, views)
        } catch (error: Exception) {
            Log.e(TAG, "Clock widget update failed (wallpaper=$includeWallpaper)", error)
            if (includeWallpaper) updateClock(context, manager, id, includeWallpaper = false)
        }
    }

    private fun applyWallpaper(context: Context, views: RemoteViews) {
        val settings = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        val savedUri = settings.getString("background_image_uri", null)
        val bitmap = savedUri?.let { decodeWidgetWallpaper(context, Uri.parse(it)) }
        if (bitmap == null) {
            views.setViewVisibility(R.id.study_widget_wallpaper, View.GONE)
            views.setViewVisibility(R.id.study_widget_wallpaper_scrim, View.GONE)
            return
        }

        try {
            views.setImageViewBitmap(R.id.study_widget_wallpaper, bitmap)
        } catch (error: Exception) {
            Log.w(TAG, "Could not attach wallpaper bitmap; rendering widget without wallpaper", error)
            bitmap.recycle()
            views.setViewVisibility(R.id.study_widget_wallpaper, View.GONE)
            views.setViewVisibility(R.id.study_widget_wallpaper_scrim, View.GONE)
            return
        }
        views.setViewVisibility(R.id.study_widget_wallpaper, View.VISIBLE)
        val dim = settings.getInt("background_dim", 42).coerceIn(0, 80)
        val dark = isDarkTheme(context)
        val scrimBase = if (dark) Color.BLACK else Color.WHITE
        val alpha = (dim * 255 / 100).coerceIn(0, 204)
        views.setInt(
            R.id.study_widget_wallpaper_scrim,
            "setBackgroundColor",
            Color.argb(alpha, Color.red(scrimBase), Color.green(scrimBase), Color.blue(scrimBase))
        )
        views.setViewVisibility(R.id.study_widget_wallpaper_scrim, View.VISIBLE)
    }

    private fun decodeWidgetWallpaper(context: Context, uri: Uri): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sample = minOf(
                bounds.outWidth / WALLPAPER_WIDTH,
                bounds.outHeight / WALLPAPER_HEIGHT
            ).coerceAtLeast(1)
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return null

            val scale = maxOf(
                WALLPAPER_WIDTH.toFloat() / decoded.width,
                WALLPAPER_HEIGHT.toFloat() / decoded.height
            )
            val scaledWidth = (decoded.width * scale).toInt().coerceAtLeast(WALLPAPER_WIDTH)
            val scaledHeight = (decoded.height * scale).toInt().coerceAtLeast(WALLPAPER_HEIGHT)
            val scaled = Bitmap.createScaledBitmap(decoded, scaledWidth, scaledHeight, true)
            if (scaled !== decoded) decoded.recycle()
            val left = ((scaled.width - WALLPAPER_WIDTH) / 2).coerceAtLeast(0)
            val top = ((scaled.height - WALLPAPER_HEIGHT) / 2).coerceAtLeast(0)
            val cropped = Bitmap.createBitmap(
                scaled, left, top, WALLPAPER_WIDTH, WALLPAPER_HEIGHT, null, false
            )
            if (cropped !== scaled) scaled.recycle()
            cropped
        } catch (_: Exception) {
            null
        }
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

    private fun setTimerActionIntent(context: Context, views: RemoteViews, action: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            this.action = action
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val requestCode = if (action == ACTION_TIMER_PAUSE) 8410 else 8411
        val pending = PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.study_widget_timer_action, pending)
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
