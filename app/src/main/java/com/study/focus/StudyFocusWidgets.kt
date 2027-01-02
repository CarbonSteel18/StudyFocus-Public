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
import android.net.Uri
import android.os.SystemClock
import java.util.concurrent.Executors
import android.util.Log
import android.view.View
import android.widget.RemoteViews

data class StudyFocusTimerSnapshot(
    val hasState: Boolean,
    val durationMinutes: Int,
    val subject: String,
    val remainingMillis: Long,
    val running: Boolean,
    val endAtMillis: Long,
    val startAtMillis: Long
)

object StudyFocusTimerStore {
    private const val PREFS = "study_focus_timer"

    fun read(context: Context): StudyFocusTimerSnapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val hasState = prefs.contains("duration_minutes")
        val configuredDefault = context.getSharedPreferences("study_focus_settings", Context.MODE_PRIVATE)
            .getInt("default_focus_minutes", 25).coerceIn(15, 60)
        val duration = prefs.getInt("duration_minutes", configuredDefault).coerceIn(1, 180)
        val subject = prefs.getString("subject", "General") ?: "General"
        val wasRunning = prefs.getBoolean("running", false)
        val endAt = prefs.getLong("end_at_millis", 0L)
        val startAt = prefs.getLong("start_at_millis", (endAt - duration * 60_000L).coerceAtLeast(0L))
        val remaining = if (wasRunning && endAt > 0L) {
            (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
        } else {
            prefs.getLong("remaining_millis", duration * 60_000L).coerceAtLeast(0L)
        }
        val running = wasRunning && endAt > 0L && remaining > 0L
        if (wasRunning && !running) {
            // A widget may observe expiry before MainActivity. Persist completion first.
            if (endAt > 0L && remaining == 0L && !prefs.getBoolean("completion_pending", false)) {
                prefs.edit().putBoolean("completion_pending", true)
                    .putString("completion_id", "focus-$endAt")
                    .putString("completion_subject", subject)
                    .putInt("completion_duration", duration)
                    .putLong("completion_ended_at", endAt)
                    .putLong("completion_started_at", startAt).commit()
            }
            prefs.edit().putBoolean("running", false)
                .putLong("remaining_millis", remaining)
                .putLong("end_at_millis", 0L).commit()
        }
        return StudyFocusTimerSnapshot(
            hasState, duration, subject, remaining, running, endAt, startAt
        )
    }


    data class PendingCompletion(val id: String, val subject: String, val durationMinutes: Int, val endedAtMillis: Long, val startedAtMillis: Long)
    fun pendingCompletion(context: Context): PendingCompletion? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("completion_pending", false)) return null
        val id = p.getString("completion_id", null) ?: return null
        return PendingCompletion(id, p.getString("completion_subject", "General") ?: "General",
            p.getInt("completion_duration", 25).coerceIn(1, 180), p.getLong("completion_ended_at", 0L), p.getLong("completion_started_at", 0L))
    }
    fun markCompletion(context: Context, id: String, subject: String, durationMinutes: Int, endedAtMillis: Long, startedAtMillis: Long) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("completion_pending", true).putString("completion_id", id)
            .putString("completion_subject", subject).putInt("completion_duration", durationMinutes.coerceIn(1, 180))
            .putLong("completion_ended_at", endedAtMillis).putLong("completion_started_at", startedAtMillis).commit()
    }
    fun acknowledgeCompletion(context: Context, id: String) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (p.getString("completion_id", null) != id) return
        p.edit().putBoolean("completion_pending", false).remove("completion_id")
            .remove("completion_subject").remove("completion_duration").remove("completion_ended_at").remove("completion_started_at").commit()
    }

    fun save(
        context: Context,
        durationMinutes: Int,
        subject: String,
        remainingMillis: Long,
        running: Boolean,
        endAtMillis: Long,
        startAtMillis: Long
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("duration_minutes", durationMinutes.coerceIn(1, 180))
            .putString("subject", subject)
            .putLong("remaining_millis", remainingMillis.coerceAtLeast(0L))
            .putBoolean("running", running)
            .putLong("end_at_millis", if (running) endAtMillis else 0L)
            .putLong("start_at_millis", startAtMillis.coerceAtLeast(0L))
            .apply()
    }
}

private object StudyFocusWallpaperCache {
    private const val MAX_WIDTH = 320
    private const val MAX_HEIGHT = 240

    private data class CacheKey(
        val source: String,
        val lastModified: Long,
        val length: Long
    )

    @Volatile private var cachedKey: CacheKey? = null
    @Volatile private var cachedBitmap: Bitmap? = null

    @Synchronized
    fun invalidate() {
        // Do not recycle here: a RemoteViews instance may still be using the old bitmap.
        cachedKey = null
        cachedBitmap = null
    }

    @Synchronized
    fun load(context: Context, source: String): Bitmap? {
        val file = java.io.File(source)
        val isPrivateFile = file.isFile
        val key = if (isPrivateFile) {
            CacheKey(file.absolutePath, file.lastModified(), file.length())
        } else {
            CacheKey(source, 0L, 0L)
        }
        if (cachedKey == key) return cachedBitmap

        fun openInput() = if (isPrivateFile) {
            java.io.FileInputStream(file)
        } else {
            context.contentResolver.openInputStream(Uri.parse(source))
        }

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openInput()?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                cachedKey = null
                cachedBitmap = null
                return null
            }

            var sample = 1
            while (bounds.outWidth / sample > MAX_WIDTH * 2 ||
                bounds.outHeight / sample > MAX_HEIGHT * 2
            ) sample *= 2

            val options = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val decoded = openInput()?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return null

            val scale = minOf(
                1f,
                MAX_WIDTH.toFloat() / decoded.width,
                MAX_HEIGHT.toFloat() / decoded.height
            )
            val result = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also { if (it !== decoded) decoded.recycle() }
            } else decoded

            cachedKey = key
            cachedBitmap = result
            result
        } catch (error: Exception) {
            Log.w("StudyFocusWidgets", "Custom wallpaper unavailable; using themed surface", error)
            cachedKey = null
            cachedBitmap = null
            null
        }
    }
}

object StudyFocusWidgetUpdater {
    /** Invalidate the decoded wallpaper and refresh every widget after a wallpaper change. */
    fun onWallpaperChanged(context: Context) {
        StudyFocusWallpaperCache.invalidate()
        updateAll(context)
    }

    private const val SETTINGS_PREFS = "study_focus_settings"
    private const val TAG = "StudyFocusWidgets"
    private val worker = Executors.newSingleThreadExecutor { task ->
        Thread(task, "StudyFocus-WidgetWorker").apply { isDaemon = true }
    }
    private val refreshQueued = java.util.concurrent.atomic.AtomicBoolean(false)
    private val refreshAgain = java.util.concurrent.atomic.AtomicBoolean(false)
    private val completionCallbacks = java.util.concurrent.CopyOnWriteArrayList<() -> Unit>()

    const val ACTION_TICK = "com.study.focus.WIDGET_TICK"
    const val ACTION_TIMER_PAUSE = "com.study.focus.WIDGET_TIMER_PAUSE"
    const val ACTION_TIMER_RESUME = "com.study.focus.WIDGET_TIMER_RESUME"

    fun updateAll(context: Context, onComplete: (() -> Unit)? = null) {
        val appContext = context.applicationContext
        if (onComplete != null) completionCallbacks.add(onComplete)
        if (!refreshQueued.compareAndSet(false, true)) {
            refreshAgain.set(true)
            return
        }
        worker.execute {
            try {
                do {
                    refreshAgain.set(false)
                    updateAllNow(appContext)
                } while (refreshAgain.getAndSet(false))
            } catch (error: Exception) {
                Log.e(TAG, "Widget refresh failed", error)
            } finally {
                refreshQueued.set(false)
                if (refreshAgain.getAndSet(false)) updateAll(appContext)
                val callbacks = completionCallbacks.toList()
                completionCallbacks.clear()
                callbacks.forEach { callback ->
                    try { callback() } catch (error: Exception) { Log.w(TAG, "Widget refresh callback failed", error) }
                }
            }
        }
    }

    private fun updateAllNow(context: Context) {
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
        try {
            val views = RemoteViews(context.packageName, R.layout.study_focus_timer_widget)
            val state = StudyFocusTimerStore.read(context)
            val duration = state.durationMinutes * 60_000L
            val remaining = state.remainingMillis
            val totalSeconds = remaining / 1000L
            val time = String.format(
                java.util.Locale.getDefault(), "%02d:%02d",
                totalSeconds / 60L, totalSeconds % 60L
            )

            if (state.running && remaining > 0L) {
                views.setChronometer(
                    R.id.study_widget_timer,
                    SystemClock.elapsedRealtime() + remaining,
                    "%s",
                    true
                )
                views.setChronometerCountDown(R.id.study_widget_timer, true)
            } else {
                // Explicitly stop the Chronometer before replacing its displayed value.
                // Updating only the TextView text leaves the previously-started
                // Chronometer running on some launchers/RemoteViews hosts.
                views.setChronometer(
                    R.id.study_widget_timer,
                    SystemClock.elapsedRealtime() + remaining,
                    "%s",
                    false
                )
                views.setChronometerCountDown(R.id.study_widget_timer, false)
                views.setTextViewText(R.id.study_widget_timer, time)
            }
            views.setTextViewText(
                R.id.study_widget_timer_caption,
                when {
                    state.running -> "FOCUSING · ${state.subject}"
                    remaining == 0L -> "SESSION COMPLETE"
                    remaining < duration -> "PAUSED · ${state.subject}"
                    else -> "READY · ${state.subject}"
                }
            )
            views.setTextViewText(
                R.id.study_widget_timer_action,
                when {
                    state.running -> "PAUSE"
                    remaining < duration && remaining > 0L -> "RESUME"
                    else -> "START"
                }
            )
            setTimerActionIntent(
                context, views,
                if (state.running) ACTION_TIMER_PAUSE else ACTION_TIMER_RESUME
            )
            applyWidgetTheme(
                context, views,
                listOf(R.id.study_widget_timer),
                listOf(R.id.study_widget_timer_caption)
            )
            applyWidgetWallpaper(context, views)
            setOpenAppIntent(context, views)
            manager.updateAppWidget(id, views)
        } catch (error: Exception) {
            Log.e(TAG, "Timer widget render failed for widgetId=$id", error)
        }
    }

    private fun updateClock(context: Context, manager: AppWidgetManager, id: Int) {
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
        applyWidgetWallpaper(context, views)
        manager.updateAppWidget(id, views)
        } catch (error: Exception) {
            Log.e(TAG, "Clock widget render failed for widgetId=$id", error)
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

    private fun applyWidgetWallpaper(context: Context, views: RemoteViews) {
        val settings = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        val uri = settings.getString("background_image_uri", null)
        if (uri.isNullOrBlank()) {
            views.setViewVisibility(R.id.study_widget_wallpaper, View.GONE)
            views.setViewVisibility(R.id.study_widget_wallpaper_scrim, View.GONE)
            return
        }

        val bitmap = StudyFocusWallpaperCache.load(context, uri)
        if (bitmap == null) {
            views.setViewVisibility(R.id.study_widget_wallpaper, View.GONE)
            views.setViewVisibility(R.id.study_widget_wallpaper_scrim, View.GONE)
            return
        }

        views.setImageViewBitmap(R.id.study_widget_wallpaper, bitmap)
        views.setViewVisibility(R.id.study_widget_wallpaper, View.VISIBLE)
        val dim = settings.getInt("background_dim", 42).coerceIn(0, 80)
        val overlay = if (isDarkTheme(context)) Color.BLACK else Color.WHITE
        val scrim = Color.argb(
            (dim * 255 / 100).coerceIn(0, 204),
            Color.red(overlay), Color.green(overlay), Color.blue(overlay)
        )
        views.setInt(R.id.study_widget_wallpaper_scrim, "setBackgroundColor", scrim)
        views.setViewVisibility(R.id.study_widget_wallpaper_scrim, View.VISIBLE)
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

private fun enqueueWidgetRefresh(
    context: Context,
    schedule: Boolean,
    pendingResult: android.content.BroadcastReceiver.PendingResult
) {
    if (schedule) StudyFocusWidgetUpdater.scheduleUpdates(context)
    StudyFocusWidgetUpdater.updateAll(context) {
        try {
            pendingResult.finish()
        } catch (error: Exception) {
            Log.w("StudyFocusWidgets", "Widget broadcast completion failed", error)
        }
    }
}

class StudyFocusTimerWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            intent.action == StudyFocusWidgetUpdater.ACTION_TICK
        ) {
            enqueueWidgetRefresh(context, schedule = true, pendingResult = goAsync())
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
        StudyFocusWidgetUpdater.updateAll(context)
    }

    override fun onEnabled(context: Context) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
    }
}

class StudyFocusClockWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            enqueueWidgetRefresh(context, schedule = true, pendingResult = goAsync())
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
        StudyFocusWidgetUpdater.updateAll(context)
    }

    override fun onEnabled(context: Context) {
        StudyFocusWidgetUpdater.scheduleUpdates(context)
    }
}
