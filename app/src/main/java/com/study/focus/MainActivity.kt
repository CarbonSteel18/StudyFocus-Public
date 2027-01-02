package com.study.focus

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.app.DatePickerDialog
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.study.focus.data.analytics.AnalyticsSession
import com.study.focus.data.analytics.AnalyticsTask
import com.study.focus.data.analytics.StudyAnalyticsCalculator
import com.study.focus.data.calendar.StudyCalendarDates
import com.study.focus.data.backup.BackupManager
import com.study.focus.data.database.FocusSessionEntity
import com.study.focus.data.database.StudyFocusDatabase
import com.study.focus.data.database.TaskEntity
import com.study.focus.data.migration.LegacyPreferencesImporter
import com.study.focus.data.repository.StudyFocusRepository
import com.study.focus.data.tasks.TaskRecurrence
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import java.io.ByteArrayOutputStream
import java.io.File
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SUBJECTS = listOf("General", "Physics", "Chemistry", "Mathematics", "Biology", "English")

private data class Task(
    val id: Long, val title: String, val subject: String, val priority: Int,
    val due: Long, val done: Boolean, val recurrence: String = "NONE",
    val recurrenceInterval: Int = 1, val subtasksJson: String = "[]"
)
private data class Session(val subject: String, val seconds: Int, val ended: Long, val assignment: Boolean = false, val id: String = "focus-$ended", val started: Long = (ended - seconds * 1000L).coerceAtLeast(0L), val status: String = "COMPLETED", val notes: String = "")

private class Store(a: Activity) {
    private val p = a.getSharedPreferences("study_focus_v2", Activity.MODE_PRIVATE)
    init {
        // Preserve tasks created by the previous StudyFocus version.
        if (!p.contains("tasks")) {
            val legacy = a.getSharedPreferences("study_focus_tasks", Activity.MODE_PRIVATE).getString("tasks", null)
            if (legacy != null) {
                try {
                    val source = JSONArray(legacy)
                    val migrated = JSONArray()
                    for (i in 0 until source.length()) {
                        val old = source.getJSONObject(i)
                        migrated.put(JSONObject().apply {
                            put("id", old.optLong("id", i.toLong() + 1L))
                            put("title", old.optString("title"))
                            put("subject", "General")
                            put("priority", old.optInt("priority", 2).coerceIn(1, 3))
                            put("due", 0L)
                            put("done", old.optBoolean("done", false))
                        })
                    }
                    p.edit().putString("tasks", migrated.toString()).apply()
                } catch (_: Exception) { /* Ignore damaged legacy data. */ }
            }
        }
    }
    fun tasks(): MutableList<Task> {
        val out = mutableListOf<Task>()
        return try {
            val a = JSONArray(p.getString("tasks", "[]") ?: "[]")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                out.add(Task(
                    o.optLong("id"), o.optString("title"), o.optString("subject", "General"),
                    o.optInt("priority", 2).coerceIn(1, 3), o.optLong("due"), o.optBoolean("done"),
                    o.optString("recurrence", "NONE"), o.optInt("recurrenceInterval", 1).coerceIn(1, 30),
                    o.optJSONArray("subtasks")?.toString() ?: "[]"
                ))
            }
            out
        } catch (_: Exception) { mutableListOf() }
    }
    fun saveTasks(list: List<Task>) {
        val a = JSONArray()
        list.forEach { t -> a.put(JSONObject().apply {
            put("id", t.id); put("title", t.title); put("subject", t.subject)
            put("priority", t.priority); put("due", t.due); put("done", t.done)
                    put("recurrence", t.recurrence)
                    put("recurrenceInterval", t.recurrenceInterval.coerceIn(1, 30))
                    put("subtasks", JSONArray(t.subtasksJson))
        }) }
        p.edit().putString("tasks", a.toString()).apply()
    }
    fun sessions(): MutableList<Session> {
        val out = mutableListOf<Session>()
        return try {
            val a = JSONArray(p.getString("sessions", "[]") ?: "[]")
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                val ended = o.optLong("ended")
                val seconds = o.optInt("seconds", o.optInt("minutes") * 60)
                out.add(Session(o.optString("subject", "General"), seconds, ended, o.optBoolean("assignment", false), o.optString("id", "focus-$ended"), o.optLong("started", (ended - seconds * 1000L).coerceAtLeast(0L)), o.optString("status", "COMPLETED"), o.optString("notes", "")))
            }
            out
        } catch (_: Exception) { mutableListOf() }
    }
    fun addSession(s: Session) {
        val all = sessions()
        if (all.none { it.id == s.id }) all.add(s)
        saveSessions(all)
    }
    fun saveSessions(list: List<Session>) {
        val a = JSONArray()
        list.takeLast(500).forEach { x -> a.put(JSONObject().apply {
            put("id", x.id); put("subject", x.subject); put("seconds", x.seconds); put("ended", x.ended); put("assignment", x.assignment); put("started", x.started); put("status", x.status); put("notes", x.notes)
        }) }
        p.edit().putString("sessions", a.toString()).commit()
    }
}

class MainActivity : Activity() {
    private val settingsPrefs by lazy { getSharedPreferences("study_focus_settings", MODE_PRIVATE) }
    private val displayedReleaseLabel: String
        get() = BuildConfig.RELEASE_LABEL + if (BuildConfig.DEBUG) " · TEST BUILD" else ""
    private var themeMode = "Dark"
    private val isLightTheme: Boolean
        get() = when (themeMode) {
            "Light" -> true
            "System" -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            else -> false
        }
    private val BG: Int get() = if (isLightTheme) 0xFFF4F3EF.toInt() else 0xFF121212.toInt()
    private val CARD: Int get() = if (isLightTheme) 0xFFFFFFFF.toInt() else 0xFF222222.toInt()
    private val FIELD: Int get() = if (isLightTheme) 0xFFEDEBE6.toInt() else 0xFF2B2B2B.toInt()
    private val FG: Int get() = if (isLightTheme) 0xFF252824.toInt() else 0xFFF0F1ED.toInt()
    private val MUTED: Int get() = if (isLightTheme) 0xFF73736F.toInt() else 0xFFA5A5A5.toInt()
    private val ACCENT: Int get() = if (isLightTheme) 0xFF747A80.toInt() else 0xFFB0B5BA.toInt()
    private val GREEN: Int get() = if (isLightTheme) 0xFF737A80.toInt() else 0xFFB0B5BA.toInt()
    private val PURPLE_LIGHT: Int get() = if (isLightTheme) 0xFF747A80.toInt() else 0xFFB0B5BA.toInt()
    private val BORDER: Int get() = if (isLightTheme) 0xFFDEDDD7.toInt() else 0xFF3A3A3A.toInt()
    private val LIGHT_SYSTEM_UI_FLAGS: Int
        get() = if (isLightTheme) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0

    private lateinit var store: Store
    private lateinit var repository: StudyFocusRepository
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var roomReady = false
    private val taskWriteMutex = Mutex()
    private var taskCache = mutableListOf<Task>()
    private var sessionCache = mutableListOf<Session>()
    private val pendingSessions = mutableListOf<Session>()
    private lateinit var page: LinearLayout
    private var tab = "Home"
    private var calendarMode = "Month"
    private var selectedCalendarDay = 0L
    private var launchAnimationShown = false
    private var releaseNotesPageOpen = false
    private var releaseNotesUpdate: UpdateCheckResult.Available? = null
    private var tasksSection = "Tasks"
    private var focusSection = "Timer"
    private var due = 0L
    private var subject = "General"
    private var duration = 25
    private var left = 25L * 60000L
    private var running = false
    private var timerEndAtMillis = 0L
    private var timerStartedAtMillis = 0L
    private val backupPrefs by lazy { getSharedPreferences("study_focus_backup", MODE_PRIVATE) }
    private var timer: CountDownTimer? = null
    private val flipDigitViews = mutableListOf<TextView>()
    private var lastFlipDigits = ""
    private var flipControlsVisible = false
    private var flip24Hour = true
    private var flipShowSeconds = true
    private var flipFullscreen = true
    private var flipDateView: TextView? = null
    private var flipPeriodView: TextView? = null
    private val flipHandler = Handler(Looper.getMainLooper())
    private val flipTicker = object : Runnable {
        override fun run() {
            if (tab == "Focus" && focusSection == "Flip Clock") updateFlipClock()
            flipHandler.postDelayed(this, 1000L)
        }
    }
    private val df = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val dtf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeMode = settingsPrefs.getString("theme_mode", "Dark") ?: "Dark"
        flip24Hour = settingsPrefs.getBoolean("flip_clock_24_hour", true)
        flipShowSeconds = settingsPrefs.getBoolean("flip_clock_show_seconds", true)
        duration = settingsPrefs.getInt("default_focus_minutes", 25).coerceIn(15, 60)
        left = duration * 60000L
        store = Store(this)
        taskCache = store.tasks()
        sessionCache = store.sessions()
        restoreTimerState()
        handleWidgetTimerAction(intent?.action)
        StudyFocusWidgetUpdater.updateAll(this)
        applyWindowTheme()
        flipHandler.post(flipTicker)
        initializeRoom()
        if (!running) checkForUpdates(manual = false)
    }
    @Deprecated("Deprecated in Android API; retained for Activity-based document picker compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data?.data == null) return
        val uri = data.data!!
        when (requestCode) {
            9101 -> exportBackupTo(uri)
            9102 -> importBackupFrom(uri)
            9103 -> {
                if (saveBackgroundImage(uri)) {
                    Toast.makeText(this, "Background image saved.", Toast.LENGTH_SHORT).show()
                    StudyFocusWidgetUpdater.onWallpaperChanged(this)
                    show()
                } else {
                    Toast.makeText(this, "Couldn't save that image. Please choose it again.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun launchBackgroundPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, 9103)
    }

    /**
     * Copy selected images into app-private storage. Document-provider URI grants can
     * disappear after restore/reinstall/provider changes, while this copy remains readable.
     */
    private fun saveBackgroundImage(uri: Uri): Boolean {
        val target = File(filesDir, "studyfocus-background-image")
        val temporary = File(filesDir, "studyfocus-background-image.tmp")
        return try {
            val input = contentResolver.openInputStream(uri) ?: return false
            input.use { source -> temporary.outputStream().use { destination -> source.copyTo(destination) } }
            val bitmap = BitmapFactory.decodeFile(temporary.absolutePath) ?: run {
                temporary.delete()
                return false
            }
            bitmap.recycle()
            if (target.exists()) target.delete()
            if (!temporary.renameTo(target)) {
                temporary.copyTo(target, overwrite = true)
                temporary.delete()
            }
            settingsPrefs.edit().putString("background_image_uri", target.absolutePath).apply()
            true
        } catch (_: Exception) {
            temporary.delete()
            false
        }
    }

    private fun addWallpaperLayer(container: FrameLayout) {
        val savedUri = settingsPrefs.getString("background_image_uri", null) ?: return
        val bitmap = try {
            val savedFile = File(savedUri)
            if (savedFile.isFile) {
                BitmapFactory.decodeFile(savedFile.absolutePath)
            } else {
                // Compatibility with backgrounds saved by older app versions.
                contentResolver.openInputStream(Uri.parse(savedUri))?.use { BitmapFactory.decodeStream(it) }
            }
        } catch (_: Exception) {
            null
        }
        if (bitmap == null) {
            // A stale/revoked legacy URI must never crash launch or be retried forever.
            settingsPrefs.edit().remove("background_image_uri").apply()
            return
        }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Custom StudyFocus background"
            setImageBitmap(bitmap)
        }
        container.addView(image, FrameLayout.LayoutParams(-1, -1))
        val dim = settingsPrefs.getInt("background_dim", 42).coerceIn(0, 80)
        val scrimColor = if (isLightTheme) Color.WHITE else Color.BLACK
        val scrim = View(this).apply {
            setBackgroundColor(Color.argb((dim * 255 / 100).coerceIn(0, 204), Color.red(scrimColor), Color.green(scrimColor), Color.blue(scrimColor)))
            isClickable = false
        }
        container.addView(scrim, FrameLayout.LayoutParams(-1, -1))
    }

    private fun launchBackupExport() {
        if (!roomReady) { Toast.makeText(this, "Database is still loading. Try again shortly.", Toast.LENGTH_SHORT).show(); return }
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, "StudyFocus-Backup.json")
        }
        startActivityForResult(intent, 9101)
    }

    private fun launchBackupImport() {
        if (!roomReady) { Toast.makeText(this, "Database is still loading. Try again shortly.", Toast.LENGTH_SHORT).show(); return }
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
        }
        startActivityForResult(intent, 9102)
    }

    private fun exportBackupTo(uri: android.net.Uri) {
        activityScope.launch {
            try {
                val portableSettings = BackupManager.BackupSettings(
                    themeMode = settingsPrefs.getString("theme_mode", "Dark") ?: "Dark",
                    defaultFocusMinutes = defaultFocusMinutes(),
                    flipClock24Hour = flip24Hour,
                    flipClockShowSeconds = flipShowSeconds,
                    focusCompletionAlert = settingsPrefs.getBoolean("focus_completion_alert", true),
                    backgroundDim = settingsPrefs.getInt("background_dim", 42).coerceIn(0, 80)
                )
                val json = withContext(Dispatchers.IO) {
                    BackupManager.createBackup(
                        repository.tasks(),
                        repository.sessions(),
                        settings = portableSettings
                    )
                }
                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(json) }
                        ?: throw IllegalStateException("Could not open the selected destination.")
                }
                backupPrefs.edit().putLong("last_export_at", System.currentTimeMillis()).apply()
                Toast.makeText(this@MainActivity, "Backup exported successfully.", Toast.LENGTH_LONG).show()
                if (tab == "Tasks" && tasksSection == "Stats") show()
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                Toast.makeText(this@MainActivity, "Backup failed: ${error.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun importBackupFrom(uri: android.net.Uri) {
        activityScope.launch {
            try {
                val parsed = withContext(Dispatchers.IO) {
                    val raw = contentResolver.openInputStream(uri)?.use { input ->
                        val output = ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var totalBytes = 0
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            totalBytes += count
                            require(totalBytes <= 10 * 1024 * 1024) {
                                "The selected backup file is too large."
                            }
                            output.write(buffer, 0, count)
                        }
                        String(output.toByteArray(), Charsets.UTF_8)
                    } ?: throw IllegalStateException("Could not read the selected file.")
                    BackupManager.parseBackup(raw)
                }

                val settingsSummary = if (parsed.settings != null) {
                    "\n\nPortable settings are included. Device-specific notification permissions and background-image files are not transferred."
                } else {
                    "\n\nThis is a version 1 backup; your current app settings will be kept."
                }
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Review backup")
                    .setMessage(
                        "Backup version ${parsed.sourceVersion}\n" +
                            "Tasks: ${parsed.tasks.size}\n" +
                            "Focus sessions: ${parsed.sessions.size}" +
                            settingsSummary +
                            "\n\nRestoring will replace your current tasks and focus history. Continue only if this is the backup you want."
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Restore") { _, _ ->
                        activityScope.launch {
                            try {
                                taskWriteMutex.withLock {
                                    val dao = StudyFocusDatabase.getInstance(applicationContext).studyFocusDao()
                                    val previousTasks = withContext(Dispatchers.IO) { repository.tasks() }
                                    val previousSessions = withContext(Dispatchers.IO) { repository.sessions() }

                                    val report = withContext(Dispatchers.IO) {
                                        BackupManager.restoreBackup(parsed, dao)
                                    }
                                    try {
                                        report.settings?.let { restored ->
                                            val saved = settingsPrefs.edit()
                                                .putString("theme_mode", restored.themeMode)
                                                .putInt("default_focus_minutes", restored.defaultFocusMinutes)
                                                .putBoolean("flip_clock_24_hour", restored.flipClock24Hour)
                                                .putBoolean("flip_clock_show_seconds", restored.flipClockShowSeconds)
                                                .putBoolean("focus_completion_alert", restored.focusCompletionAlert)
                                                .putInt("background_dim", restored.backgroundDim)
                                                .commit()
                                            check(saved) { "Could not save restored app settings." }
                                        }
                                    } catch (settingsError: Exception) {
                                        withContext(Dispatchers.IO) {
                                            dao.replaceAllData(previousTasks, previousSessions)
                                        }
                                        throw settingsError
                                    }

                                    val persisted = withContext(Dispatchers.IO) {
                                        repository.tasks() to repository.sessions()
                                    }
                                    taskCache = persisted.first.map {
                                        Task(it.id, it.title, it.subject, it.priority, it.dueAtMillis, it.isDone)
                                    }.toMutableList()
                                    sessionCache = persisted.second.map {
                                        Session(it.subject, it.durationSeconds, it.endedAtMillis, it.isAssignment,
                                            it.id, it.startedAtMillis, it.status, it.notes)
                                    }.toMutableList()
                                    store.saveTasks(taskCache)
                                    store.saveSessions(sessionCache)

                                    report.settings?.let { restored ->
                                        themeMode = restored.themeMode
                                        flip24Hour = restored.flipClock24Hour
                                        flipShowSeconds = restored.flipClockShowSeconds
                                        duration = restored.defaultFocusMinutes
                                    }
                                }
                                StudyFocusWidgetUpdater.updateAll(this@MainActivity)
                                recreate()
                                Toast.makeText(
                                    this@MainActivity,
                                    "Restored ${parsed.tasks.size} tasks and ${parsed.sessions.size} sessions.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (error: Exception) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Restore failed: ${error.message ?: "invalid backup"}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                    .show()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Backup could not be read: ${error.message ?: "invalid backup"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onBackPressed() {
        when {
            releaseNotesPageOpen -> {
                releaseNotesPageOpen = false
                releaseNotesUpdate = null
                show()
            }
            tab == "Focus" && focusSection == "Flip Clock" -> { focusSection = "Timer"; show() }
            tab == "Tasks" && tasksSection == "History" -> { tasksSection = "Stats"; show() }
            tab == "Tasks" && tasksSection == "Stats" -> { tasksSection = "Tasks"; show() }
            else -> super.onBackPressed()
        }
    }

    override fun onDestroy() {
        timer?.cancel()
        activityScope.cancel()
        flipHandler.removeCallbacks(flipTicker)
        applyFlipImmersiveMode(false)
        super.onDestroy()
    }

    private fun initializeRoom() {
        val database = StudyFocusDatabase.getInstance(applicationContext)
        repository = StudyFocusRepository(database.studyFocusDao())
        activityScope.launch {
            try {
                val imported = withContext(Dispatchers.IO) {
                    LegacyPreferencesImporter.migrate(applicationContext, database.studyFocusDao())
                }
                // Keep the SharedPreferences snapshot as a recovery source until every
                // locally saved session is represented in Room. This also covers process death
                // after the completion marker was acknowledged but before the Room write ran.
                val localSessions = (sessionCache.toList() + pendingSessions).distinctBy { it.id }
                val persisted = withContext(Dispatchers.IO) {
                    repository.tasks() to repository.sessions()
                }
                taskCache = persisted.first.map {
                    Task(it.id, it.title, it.subject, it.priority, it.dueAtMillis, it.isDone)
                }.toMutableList()
                sessionCache = persisted.second.map {
                    Session(it.subject, it.durationSeconds, it.endedAtMillis, it.isAssignment, it.id, it.startedAtMillis, it.status, it.notes)
                }.toMutableList()
                val queued = localSessions.filterNot { pending ->
                    sessionCache.any { existing ->
                        existing.id == pending.id ||
                            (existing.subject == pending.subject &&
                                existing.seconds == pending.seconds &&
                                existing.ended == pending.ended &&
                                existing.assignment == pending.assignment)
                    }
                }
                if (queued.isNotEmpty()) {
                    withContext(Dispatchers.IO) {
                        queued.forEach { session ->
                            repository.addSession(FocusSessionEntity(
                                id = session.id,
                                subject = session.subject,
                                durationSeconds = session.seconds,
                                endedAtMillis = session.ended,
                                isAssignment = session.assignment
                            ))
                        }
                    }
                    sessionCache.addAll(queued)
                    store.saveSessions(sessionCache)
                }
                pendingSessions.clear()
                roomReady = true
                show()
                if (imported.recoveredPayloads.isNotEmpty()) {
                    Toast.makeText(this@MainActivity,
                        "Some older entries were saved for recovery.", Toast.LENGTH_LONG).show()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the SharedPreferences-backed app usable if Room setup or import fails.
                roomReady = false
                taskCache = taskList()
                sessionCache = sessionList()
                show()
                Toast.makeText(this@MainActivity,
                    "Local database setup failed. Existing saved data is still available.",
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun taskList(): MutableList<Task> = taskCache.toMutableList()
    private fun sessionList(): MutableList<Session> = sessionCache.toMutableList()

    private fun saveTasks(tasks: List<Task>) {
        val snapshot = tasks.toList()
        taskCache = snapshot.toMutableList()
        store.saveTasks(snapshot)
        if (roomReady) activityScope.launch {
            taskWriteMutex.withLock {
                repository.saveTasks(snapshot.map {
                    TaskEntity(it.id, it.title, it.subject, it.priority, it.due, it.done, it.recurrence, it.recurrenceInterval, it.subtasksJson)
                })
            }
        }
    }

    private fun addSession(session: Session) {
        if (sessionCache.any { it.id == session.id }) return
        sessionCache.add(session)
        while (sessionCache.size > 500) sessionCache.removeAt(0)
        store.addSession(session)
        if (!roomReady) pendingSessions.add(session)
        if (roomReady) activityScope.launch {
            repository.addSession(FocusSessionEntity(
                id = session.id,
                subject = session.subject,
                durationSeconds = session.seconds,
                endedAtMillis = session.ended,
                isAssignment = session.assignment,
                startedAtMillis = session.started,
                status = session.status,
                notes = session.notes
            ))
        }
    }

    @Suppress("DEPRECATION")
    private fun applyWindowTheme() {
        window.statusBarColor = BG
        window.navigationBarColor = BG
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE or LIGHT_SYSTEM_UI_FLAGS
    }

    @Suppress("DEPRECATION")
    private fun applyFlipImmersiveMode(enabled: Boolean) {
        flipFullscreen = enabled
        if (enabled) {
            window.decorView.systemUiVisibility =
                (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or LIGHT_SYSTEM_UI_FLAGS)
        } else {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE or LIGHT_SYSTEM_UI_FLAGS
        }
    }
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun shape(c: Int) = GradientDrawable().apply {
        setColor(c)
        cornerRadius = dp(15).toFloat()
        if (c == CARD) setStroke(dp(1), BORDER)
    }
    private fun txt(s: CharSequence, size: Float = 14f, color: Int = FG, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun col() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private fun gap(p: LinearLayout, n: Int = 9) { p.addView(View(this), LinearLayout.LayoutParams(1, dp(n))) }
    private fun card(p: LinearLayout): LinearLayout {
        val glass = if (isLightTheme) 0xE8FFFFFF.toInt() else 0x32FFFFFF.toInt()
        val v = col().apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(17).toFloat()
                setColor(glass)
                setStroke(dp(1), BORDER)
            }
            setPadding(dp(15), dp(15), dp(15), dp(15))
        }
        p.addView(v, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(11) }); return v
    }
    private fun metalButton(primary: Boolean): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        if (primary) {
            if (isLightTheme) intArrayOf(0xFFD0D2D4.toInt(), 0xFFB8BCC0.toInt())
            else intArrayOf(0xFFB8BCC0.toInt(), 0xFF969CA2.toInt())
        } else {
            if (isLightTheme) intArrayOf(0xFFF7F4FA.toInt(), 0xFFE8E2EE.toInt())
            else intArrayOf(0xFF393540.toInt(), 0xFF29262F.toInt())
        }
    ).apply {
        cornerRadius = dp(15).toFloat()
        setStroke(dp(1), if (primary) 0xFF858B91.toInt() else BORDER)
    }
    private fun btn(s: String, primary: Boolean = false, f: () -> Unit) = Button(this).apply {
        text = s; isAllCaps = false; textSize = 13f
        setTextColor(if (primary) 0xFF202820.toInt() else FG)
        background = metalButton(primary)
        stateListAnimator = null
        setOnClickListener { f() }
    }
    private fun field(h: String) = EditText(this).apply {
        hint = h; setHintTextColor(MUTED); setTextColor(FG); setSingleLine(true)
        background = shape(FIELD); setPadding(dp(12), dp(8), dp(12), dp(8))
    }
    private fun spin(items: List<String>) = Spinner(this).apply {
        adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, items)
        background = shape(FIELD)
    }
    private fun show() {
        if (tab == "Focus" && focusSection == "Flip Clock") {
            applyFlipImmersiveMode(true)
            flipControlsVisible = false
            flipTimer()
            return
        }
        applyFlipImmersiveMode(false)
        val root = col().apply { setBackgroundColor(Color.TRANSPARENT) }
        val head = row().apply { setPadding(dp(20), dp(18), dp(20), dp(12)) }
        if (releaseNotesPageOpen) {
            head.addView(txt("What's New", 24f, FG, true), LinearLayout.LayoutParams(0, -2, 1f))
            head.addView(btn("Close", false) {
                releaseNotesPageOpen = false
                releaseNotesUpdate = null
                show()
            })
        } else {
            head.addView(txt(tab, 25f, FG, true), LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(head)
        val scroll = ScrollView(this)
        page = col().apply { setPadding(dp(20), dp(8), dp(20), dp(18)) }
        scroll.addView(page)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        if (tab == "Tasks") {
            page.addView(sectionSwitch("Tasks", "Stats", tasksSection) { tasksSection = it; show() })
        } else if (tab == "Focus") {
            page.addView(sectionSwitch("Timer", "Flip Clock", focusSection) { focusSection = it; show() })
        }
        if (!releaseNotesPageOpen) {
            val nav = row().apply { background = shape(CARD); setPadding(dp(5), dp(5), dp(5), dp(5)) }
            listOf(Triple("Home", "⌂", "Home"), Triple("Tasks", "☷", "Tasks"),
                Triple("Calendar", "▦", "Calendar"), Triple("Focus", "◷", "Focus"), Triple("Settings", "⚙", "Settings")).forEach { (name, symbol, label) ->
                val selected = tab == name
                val item = col().apply {
                    gravity = Gravity.CENTER
                    background = if (selected) shape(FIELD) else null
                    setPadding(dp(3), dp(7), dp(3), dp(7))
                    isClickable = true; isFocusable = true; contentDescription = label
                    setOnClickListener { tab = name; show() }
                }
                item.addView(txt(symbol, if (name == "Focus") 24f else 19f, if (selected) PURPLE_LIGHT else MUTED, selected).apply {
                    gravity = Gravity.CENTER
                    includeFontPadding = false
                })
                item.addView(txt(label, 10f, if (selected) PURPLE_LIGHT else MUTED, selected).apply { gravity = Gravity.CENTER })
                nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
            }
            root.addView(nav, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(12), dp(4), dp(12), dp(10)) })
        }
        val host = FrameLayout(this).apply {
            setBackgroundColor(BG)
            addWallpaperLayer(this)
            addView(root, FrameLayout.LayoutParams(-1, -1))
        }
        var launchOverlay: View? = null
        if (!launchAnimationShown) {
            launchAnimationShown = true
            launchOverlay = createLaunchOverlay()
            host.addView(launchOverlay, FrameLayout.LayoutParams(-1, -1))
        }
        setContentView(host)
        if (releaseNotesPageOpen) {
            releaseNotesPage()
        } else {
            when (tab) {
                "Home" -> home()
                "Tasks" -> when (tasksSection) { "Stats" -> stats(); "History" -> sessionHistory(); else -> tasks() }
                "Calendar" -> calendar()
                "Focus" -> focus()
                "Settings" -> settings()
            }
        }
        launchOverlay?.let { overlay ->
            overlay.post { playLaunchAnimation(overlay) }
        }
    }

    private fun createLaunchOverlay(): View {
        val overlay = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val iconFrame = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(25).toFloat()
                setColor(0xFF090A0B.toInt())
            }
            cameraDistance = dp(1200).toFloat()
        }
        val icon = ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "StudyFocus app icon"
        }
        iconFrame.addView(icon, FrameLayout.LayoutParams(-1, -1))
        val gleam = object : View(this) {
            private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = dp(2).toFloat()
                shader = SweepGradient(
                    dp(58).toFloat(), dp(58).toFloat(),
                    intArrayOf(0x00FFFFFF, 0xFFFFFFFF.toInt(), 0x00FFFFFF, 0x00FFFFFF),
                    floatArrayOf(0f, 0.10f, 0.22f, 1f)
                )
            }
            private val bounds = RectF(dp(2).toFloat(), dp(2).toFloat(), dp(114).toFloat(), dp(114).toFloat())
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                canvas.drawRoundRect(bounds, dp(25).toFloat(), dp(25).toFloat(), edgePaint)
            }
        }.apply { setLayerType(View.LAYER_TYPE_SOFTWARE, null) }
        iconFrame.addView(gleam, FrameLayout.LayoutParams(dp(116), dp(116)))
        overlay.addView(iconFrame, FrameLayout.LayoutParams(dp(116), dp(116), Gravity.CENTER))
        val streak = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(0x00FFFFFF, 0xFFFFFFFF.toInt(), 0xFFB0B5BA.toInt(), 0x00FFFFFF)
            )
            alpha = 0f
            scaleX = 0.18f
        }
        overlay.addView(streak, FrameLayout.LayoutParams(dp(190), dp(3), Gravity.CENTER))
        overlay.tag = listOf(iconFrame, gleam, streak)
        return overlay
    }

    private fun playLaunchAnimation(overlay: View) {
        val parts = overlay.tag as? List<*> ?: return
        val iconFrame = parts.getOrNull(0) as? View ?: return
        val gleam = parts.getOrNull(1) as? View ?: return
        val streak = parts.getOrNull(2) as? View ?: return
        iconFrame.animate()
            .rotationY(88f)
            .alpha(0f)
            .setDuration(560L)
            .setInterpolator(android.view.animation.AccelerateDecelerateInterpolator())
            .start()
        gleam.animate().rotation(360f).alpha(0f).setDuration(560L).start()
        streak.animate().alpha(1f).scaleX(1f).setStartDelay(390L).setDuration(170L)
            .withEndAction { streak.animate().alpha(0f).setDuration(180L).start() }
            .start()
        overlay.postDelayed({
            overlay.animate().alpha(0f).setDuration(320L).withEndAction {
                (overlay.parent as? android.view.ViewGroup)?.removeView(overlay)
            }.start()
        }, 650L)
    }

    private fun sectionSwitch(first: String, second: String, selected: String, onSelect: (String) -> Unit): LinearLayout {
        val switch = row().apply { background = shape(CARD); setPadding(dp(4), dp(4), dp(4), dp(4)) }
        listOf(first, second).forEach { label ->
            val active = selected == label
            val option = txt(label, 13f, if (active) FG else MUTED, active).apply {
                gravity = Gravity.CENTER; background = if (active) shape(FIELD) else null
                setPadding(dp(8), dp(11), dp(8), dp(11)); isClickable = true; isFocusable = true
                setOnClickListener { onSelect(label) }
            }
            switch.addView(option, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
        return switch
    }

    private fun metric(p: LinearLayout, v: String, cap: String, c: Int) {
        val b = col(); b.addView(txt(v, 22f, c, true)); b.addView(txt(cap, 10f, MUTED))
        p.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
    }
    private fun home() {
        val all = taskList()
        val sessions = sessionList()
        val todaySessions = sessions.filter { today(it.ended) }
        val todayMinutes = todaySessions.sumOf { it.seconds } / 60
        val completed = all.count { it.done }
        val pending = all.count { !it.done }
        val completion = if (all.isEmpty()) 0 else completed * 100 / all.size
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = if (hour < 12) "Good morning." else if (hour < 17) "Good afternoon." else "Good evening."

        // A compact, mobile-first overview keeps the most useful information above the fold.
        val welcome = card(page)
        welcome.addView(txt("YOUR STUDY SPACE", 10f, ACCENT, true))
        gap(welcome, 7)
        welcome.addView(txt(greeting, 23f, FG, true))
        gap(welcome, 3)
        welcome.addView(txt(SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(Date()), 12f, MUTED))
        gap(welcome, 17)

        val overview = row()
        metric(overview, "$todayMinutes min", "Focused today", ACCENT)
        metric(overview, pending.toString(), "Open tasks", PURPLE_LIGHT)
        metric(overview, "$completion%", "Task progress", GREEN)
        welcome.addView(overview)
        gap(welcome, 13)

        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            this.progress = completion
            progressTintList = android.content.res.ColorStateList.valueOf(ACCENT)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(FIELD)
            isIndeterminate = false
        }
        welcome.addView(progress, LinearLayout.LayoutParams(-1, dp(6)))

        val focusCard = card(page)
        focusCard.addView(txt("FOCUS SESSION", 10f, ACCENT, true))
        gap(focusCard, 8)
        focusCard.addView(txt(
            if (running) "Welcome back to your session." else "Make room for focused work.",
            18f, FG, true
        ))
        gap(focusCard, 5)
        focusCard.addView(txt(
            if (running) "In progress · ${time(left)} remaining" else "Choose a subject and settle into a focused session.",
            12f, MUTED
        ))
        gap(focusCard, 13)
        focusCard.addView(btn(
            if (running) "Continue session  →" else "Start a focus session  →", true
        ) { tab = "Focus"; show() })

        val tasksCard = card(page)
        val taskHeader = row()
        taskHeader.addView(txt("UP NEXT", 10f, ACCENT, true), LinearLayout.LayoutParams(0, -2, 1f))
        taskHeader.addView(txt("$pending open", 10f, MUTED, true))
        tasksCard.addView(taskHeader)
        gap(tasksCard, 10)
        val next = all.filter { !it.done }
            .sortedWith(compareBy<Task> { if (it.due == 0L) Long.MAX_VALUE else it.due }.thenBy { it.priority })
            .take(3)
        if (next.isEmpty()) {
            tasksCard.addView(txt(
                if (all.isEmpty()) "Your task list is clear. Add a task when something needs your attention."
                else "Everything is completed. Take a moment to enjoy the progress.",
                13f, MUTED
            ))
        } else {
            next.forEachIndexed { index, task ->
                val line = row().apply { gravity = Gravity.CENTER_VERTICAL }
                line.addView(txt("○", 18f, ACCENT, true).apply {
                    setPadding(0, 0, dp(10), 0)
                })
                val detail = col()
                detail.addView(txt(task.title, 13f, FG, true).apply {
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                })
                val dueLabel = if (task.due > 0L) " · Due " + df.format(Date(task.due)) else ""
                val priorityLabel = when (task.priority) {
                    1 -> "High"
                    2 -> "Medium"
                    else -> "Low"
                }
                detail.addView(txt(task.subject + " · " + priorityLabel + dueLabel, 10f, MUTED))
                line.addView(detail, LinearLayout.LayoutParams(0, -2, 1f))
                tasksCard.addView(line)
                if (index != next.lastIndex) gap(tasksCard, 11)
            }
        }
        gap(tasksCard, 12)
        tasksCard.addView(btn("View all tasks  →", false) { tab = "Tasks"; show() })

        val daily = (6 downTo 0).map { offset ->
            val startDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val from = startDay.timeInMillis
            val until = from + 24L * 60L * 60L * 1000L
            val minutes = sessions.filter { it.ended >= from && it.ended < until }.sumOf { it.seconds } / 60
            (startDay.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault()) ?: "") to minutes
        }
        val weekMinutes = daily.sumOf { it.second }
        val weekCard = card(page)
        val weekHeader = row()
        weekHeader.addView(txt("WEEKLY FOCUS", 10f, ACCENT, true), LinearLayout.LayoutParams(0, -2, 1f))
        weekHeader.addView(txt("$weekMinutes min", 12f, FG, true))
        weekCard.addView(weekHeader)
        gap(weekCard, 5)
        weekCard.addView(txt("Your focused time over the last seven days.", 11f, MUTED))
        gap(weekCard, 13)

        val maxMinutes = maxOf(1, daily.maxOfOrNull { it.second } ?: 0)
        val chart = row().apply { gravity = Gravity.BOTTOM }
        daily.forEachIndexed { index, (day, minutes) ->
            val isToday = index == daily.lastIndex
            val column = col().apply { gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL }
            val track = FrameLayout(this).apply { background = shape(FIELD) }
            val barHeight = if (minutes == 0) 3 else maxOf(8, 68 * minutes / maxMinutes)
            val bar = View(this).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    if (isToday) intArrayOf(ACCENT, PURPLE_LIGHT)
                    else intArrayOf(PURPLE_LIGHT, ACCENT)
                ).apply { cornerRadius = dp(6).toFloat() }
            }
            track.addView(bar, FrameLayout.LayoutParams(-1, dp(barHeight), Gravity.BOTTOM))
            column.addView(track, LinearLayout.LayoutParams(-1, dp(76)))
            gap(column, 5)
            column.addView(txt(if (isToday) "Today" else day, 9f, if (isToday) FG else MUTED, isToday).apply {
                gravity = Gravity.CENTER
            })
            chart.addView(column, LinearLayout.LayoutParams(0, -2, 1f).apply {
                leftMargin = dp(3); rightMargin = dp(3)
            })
        }
        weekCard.addView(chart)

        val quick = card(page)
        quick.addView(txt("QUICK LAUNCH", 10f, ACCENT, true))
        gap(quick, 8)
        quick.addView(btn("Open Spotify", false) { launchApp("com.spotify.music", "Spotify") })

        page.addView(txt(displayedReleaseLabel, 10f, MUTED).apply {
            gravity = Gravity.END
            alpha = 0.65f
            setPadding(0, dp(4), dp(2), dp(8))
        }, LinearLayout.LayoutParams(-1, -2))
    }
    private var selectedTaskSubject: String = "All subjects"

    private fun tasks() {
        val name = field("What do you need to study?")
        val subj = spin(SUBJECTS)
        val priority = spin(listOf("High priority", "Medium priority", "Low priority"))
        val recurrence = spin(listOf("Does not repeat", "Daily", "Weekly", "Monthly"))
        val subtasks = field("Checklist items (comma-separated, optional)")
        lateinit var dateBtn: Button
        dateBtn = btn(if (due == 0L) "＋ Add due date (optional)" else "Due " + df.format(Date(due))) {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                due = Calendar.getInstance().apply { set(y, m, d, 23, 59, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
                dateBtn.text = "Due " + df.format(Date(due))
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
        }
        val form = card(page)
        form.addView(txt("ADD A TASK", 10f, ACCENT, true)); gap(form, 8)
        form.addView(name, LinearLayout.LayoutParams(-1, dp(50))); gap(form, 7)
        form.addView(txt("Subject", 11f, MUTED)); form.addView(subj); gap(form, 7)
        form.addView(txt("Priority", 11f, MUTED)); form.addView(priority); gap(form, 7)
        form.addView(txt("Repeat", 11f, MUTED)); form.addView(recurrence); gap(form, 7)
        form.addView(subtasks, LinearLayout.LayoutParams(-1, dp(50))); gap(form, 7)
        form.addView(dateBtn); gap(form, 8)
        form.addView(btn("Add task", true) {
            val s = name.text.toString().trim()
            if (s.isEmpty()) name.error = "Enter a task name" else {
                val list = taskList()
                val checklist = subtasks.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(30)
                val repeat = listOf("NONE", "DAILY", "WEEKLY", "MONTHLY")[recurrence.selectedItemPosition]
                list.add(Task(
                    (list.maxOfOrNull { it.id } ?: 0L) + 1L, s, subj.selectedItem.toString(),
                    priority.selectedItemPosition + 1, due, false, repeat, 1, JSONArray(checklist).toString()
                ))
                saveTasks(list); due = 0L; show()
                Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show()
            }
        })
        val all = taskList()
        val filter = spin(listOf("All subjects") + SUBJECTS)
        filter.setSelection((if (selectedTaskSubject == "All subjects") 0 else SUBJECTS.indexOf(selectedTaskSubject) + 1).coerceAtLeast(0))
        page.addView(txt("FILTER BY SUBJECT", 10f, MUTED, true)); page.addView(filter); gap(page, 8)
        filter.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val value = if (position == 0) "All subjects" else SUBJECTS[position - 1]
                if (selectedTaskSubject != value) {
                    selectedTaskSubject = value
                    show()
                }
            }
        }
        val chosen = if (selectedTaskSubject == "All subjects") all else all.filter { it.subject == selectedTaskSubject }
        val open = chosen.filter { !it.done }.sortedWith(compareBy<Task> { if (it.due > 0L && it.due < System.currentTimeMillis()) 0 else 1 }.thenBy { it.priority }.thenBy { if (it.due == 0L) Long.MAX_VALUE else it.due })
        val overdue = open.filter { it.due > 0L && it.due < System.currentTimeMillis() }
        val done = chosen.filter { it.done }
        if (overdue.isNotEmpty()) {
            page.addView(txt("OVERDUE · " + overdue.size, 10f, 0xFFFF6B6B.toInt(), true)); gap(page, 7)
            overdue.forEach { taskRow(it) }
        }
        page.addView(txt("PENDING · " + open.size, 10f, MUTED, true)); gap(page, 7)
        if (open.isEmpty()) page.addView(txt("No pending tasks. Nice work!", 13f, MUTED))
        open.filterNot { it in overdue }.forEach { taskRow(it) }
        page.addView(txt("COMPLETED · " + done.size, 10f, MUTED, true)); gap(page, 7)
        done.forEach { taskRow(it) }
        if (done.isNotEmpty()) page.addView(btn("Clear completed", false) {
            saveTasks(taskList().filterNot { it.done }); show()
        })
    }
    private fun taskRow(t: Task) {
        val box = card(page); val line = row()
        line.addView(txt(if (t.done) "✓" else "○", 21f, if (t.done) GREEN else ACCENT, true).apply {
            setPadding(0, 0, dp(10), 0)
            setOnClickListener {
                val list = taskList()
                val target = list.firstOrNull { it.id == t.id } ?: return@setOnClickListener
                val completing = !target.done
                val updated = list.map { if (it.id == t.id) it.copy(done = completing) else it }.toMutableList()
                if (completing && target.recurrence != "NONE") {
                    val nextDue = TaskRecurrence.nextDueAtMillis(target.due, target.recurrence, target.recurrenceInterval)
                    val nextId = (updated.maxOfOrNull { it.id } ?: 0L) + 1L
                    val resetChecklist = try {
                        val old = JSONArray(target.subtasksJson); val fresh = JSONArray()
                        for (i in 0 until old.length()) {
                            val item = old.opt(i)
                            fresh.put(if (item is JSONObject) JSONObject(item.toString()).put("done", false) else item)
                        }; fresh.toString()
                    } catch (_: Exception) { "[]" }
                    updated.add(target.copy(id = nextId, due = nextDue, done = false, subtasksJson = resetChecklist))
                }
                saveTasks(updated); show()
            }
        })
        val details = col()
        val title = txt(t.title, 14f, if (t.done) MUTED else FG, true)
        if (t.done) title.paintFlags = title.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
        details.addView(title)
        val p = listOf("High", "Medium", "Low")[t.priority - 1]
        val dueText = if (t.due > 0) " · Due " + df.format(Date(t.due)) else ""
        val repeatText = if (t.recurrence == "NONE") "" else " · " + t.recurrence.lowercase().replaceFirstChar { it.uppercase() }
        val overdueText = if (!t.done && t.due > 0L && t.due < System.currentTimeMillis()) " · OVERDUE" else ""
        details.addView(txt(t.subject + " · " + p + " priority" + dueText + repeatText + overdueText, 10f, if (overdueText.isNotEmpty()) 0xFFFF6B6B.toInt() else MUTED))
        val checklist = try { JSONArray(t.subtasksJson) } catch (_: Exception) { JSONArray() }
        if (checklist.length() > 0) {
            details.addView(txt(checklist.length().toString() + " checklist items · tap to manage", 10f, ACCENT).apply {
                setOnClickListener {
                    val labels = Array(checklist.length()) { i -> checklist.optJSONObject(i)?.optString("title") ?: checklist.optString(i) }
                    val checked = BooleanArray(checklist.length()) { i -> checklist.optJSONObject(i)?.optBoolean("done", false) ?: false }
                    AlertDialog.Builder(this@MainActivity).setTitle(t.title + " checklist")
                        .setMultiChoiceItems(labels, checked) { _, which, value -> checked[which] = value }
                        .setPositiveButton("Save") { _, _ ->
                            val updated = JSONArray()
                            for (i in labels.indices) updated.put(JSONObject().put("title", labels[i]).put("done", checked[i]))
                            saveTasks(taskList().map { if (it.id == t.id) it.copy(subtasksJson = updated.toString()) else it })
                            show()
                        }.setNegativeButton("Cancel", null).show()
                }
            })
        }
        line.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        line.addView(txt("×", 21f, MUTED).apply { setOnClickListener { saveTasks(taskList().filterNot { it.id == t.id }); show() } })
        box.addView(line)
    }
    private fun focus() {
        val box = card(page).apply { gravity = Gravity.CENTER_HORIZONTAL }
        box.addView(txt("FOCUS TIMER", 10f, ACCENT, true)); gap(box, 18)
        box.addView(txt(time(left), 50f, FG, true).apply { gravity = Gravity.CENTER })
        box.addView(txt(if (running) "Session in progress · " + subject else "Ready when you are", 12f, MUTED).apply { gravity = Gravity.CENTER })
        gap(box, 18)
        val presets = row()
        listOf(15, 25, 45, 60).forEach { n ->
            presets.addView(btn(n.toString() + "m", duration == n) {
                if (!running && timerStartedAtMillis == 0L) { duration = n; left = n * 60000L; persistTimerState(); show() }
            },
                LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
        box.addView(presets); gap(box, 14)
        box.addView(txt("Study subject", 11f, MUTED))
        val sp = spin(SUBJECTS); sp.setSelection(SUBJECTS.indexOf(subject).coerceAtLeast(0)); sp.isEnabled = !running && timerStartedAtMillis == 0L
        sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p: AdapterView<*>?) {}
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (timerStartedAtMillis == 0L && subject != SUBJECTS[pos]) {
                    subject = SUBJECTS[pos]
                    persistTimerState()
                }
            }
        }
        box.addView(sp); gap(box, 14)
        val controls = row()
        controls.addView(btn(if (running) "Pause" else "Start session", true) { if (running) pause() else start() },
            LinearLayout.LayoutParams(0, dp(48), 1f).apply { rightMargin = dp(5) })
        controls.addView(btn("Reset", false) { reset() }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(5) })
        box.addView(controls)
        val note = card(page)
        note.addView(txt("MAKE IT COUNT", 10f, ACCENT, true)); gap(note, 6)
        note.addView(txt("Silence notifications, choose one goal, and take a short break when the session ends. Completed sessions appear in your study stats.", 13f, MUTED))
    }
    private fun persistTimerState() {
        StudyFocusTimerStore.save(
            this, duration, subject, left, running, timerEndAtMillis, timerStartedAtMillis
        )
        StudyFocusWidgetUpdater.updateAll(this)
    }

    private fun restoreTimerState() {
        val state = StudyFocusTimerStore.read(this)
        val recoveredCompletion = StudyFocusTimerStore.pendingCompletion(this)
        recoveredCompletion?.let { completion ->
            addSession(Session(completion.subject, completion.durationMinutes * 60, completion.endedAtMillis, false, completion.id, completion.startedAtMillis, "COMPLETED"))
            StudyFocusTimerStore.acknowledgeCompletion(this, completion.id)
        }
        if (!state.hasState) return
        duration = state.durationMinutes
        subject = state.subject
        left = state.remainingMillis
        val wasRunning = state.running
        timerEndAtMillis = state.endAtMillis
        timerStartedAtMillis = if (recoveredCompletion != null && !state.running) 0L else state.startAtMillis
        if (wasRunning) {
            left = (timerEndAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            if (left == 0L) {
                running = false
                val completedAt = timerEndAtMillis
                addSession(Session(subject, duration * 60, completedAt, false, "focus-$completedAt", timerStartedAtMillis, "COMPLETED"))
                timerStartedAtMillis = 0L
                persistTimerState()
            } else {
                start()
            }
        } else {
            running = false
        }
    }

    private fun start() {
        if (left <= 0L) {
            duration = defaultFocusMinutes()
            left = duration * 60000L
        }
        if (timerStartedAtMillis <= 0L) timerStartedAtMillis = System.currentTimeMillis()
        running = true
        timerEndAtMillis = System.currentTimeMillis() + left
        persistTimerState()
        LiveStatusService.startTimer(this, subject, timerEndAtMillis)
        timer = object : CountDownTimer(left, 1000L) {
            override fun onTick(ms: Long) {
                left = ms
                if (tab == "Focus" && focusSection == "Timer") show()
            }
            override fun onFinish() {
                val completedAt = timerEndAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
                val completionId = "focus-$completedAt"
                StudyFocusTimerStore.markCompletion(this@MainActivity, completionId, subject, duration, completedAt, timerStartedAtMillis)
                addSession(Session(subject, duration * 60, completedAt, false, completionId, timerStartedAtMillis, "COMPLETED"))
                StudyFocusTimerStore.acknowledgeCompletion(this@MainActivity, completionId)
                left = 0L
                running = false
                timerEndAtMillis = 0L
                timerStartedAtMillis = 0L
                persistTimerState()
                LiveStatusService.refreshAfterTimer(this@MainActivity)
                if (settingsPrefs.getBoolean("focus_completion_alert", true)) {
                    Toast.makeText(this@MainActivity, "Focus session complete!", Toast.LENGTH_LONG).show()
                }
                show()
            }
        }.start()
        show()
    }

    private fun pause() {
        left = if (running && timerEndAtMillis > 0L)
            (timerEndAtMillis - System.currentTimeMillis()).coerceAtLeast(0L) else left
        timer?.cancel()
        running = false
        timerEndAtMillis = 0L
        persistTimerState()
        LiveStatusService.refreshAfterTimer(this)
        show()
    }

    private fun reset() {
        if (running && timerEndAtMillis > 0L) {
            left = (timerEndAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        }
        timer?.cancel()
        running = false
        timerEndAtMillis = 0L
        val elapsedSeconds = ((duration * 60000L - left).coerceAtLeast(0L) / 1000L).toInt()
        if (timerStartedAtMillis > 0L && elapsedSeconds > 0) {
            val endedAt = System.currentTimeMillis()
            addSession(Session(subject, elapsedSeconds, endedAt, false, "focus-reset-${UUID.randomUUID()}", timerStartedAtMillis, "INTERRUPTED"))
        }
        timerStartedAtMillis = 0L
        if (left <= 0L) duration = defaultFocusMinutes()
        left = duration * 60000L
        persistTimerState()
        LiveStatusService.refreshAfterTimer(this)
        show()
    }
    private fun time(ms: Long) = String.format(Locale.getDefault(), "%02d:%02d", ms / 60000L, (ms / 1000L) % 60L)
    private fun formatElapsed(ms: Long): String {
        val totalSeconds = ms / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0) String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
        else String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
    }

    private fun flipTimer() {
        val root = FrameLayout(this).apply {
            setBackgroundColor(BG)
            addWallpaperLayer(this)
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(20), dp(10), dp(20))
        }
        val brand = txt("STUDYFOCUS  ·  FLIP CLOCK", 10f, MUTED, true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
        }
        content.addView(brand)
        gap(content, 24)

        val clockRow = row().apply { gravity = Gravity.CENTER }
        flipDigitViews.clear()
        lastFlipDigits = ""
        val initial = currentFlipTime()
        val initialDigits = initial.first
        val chars = if (flipShowSeconds) initialDigits.toList() else initialDigits.take(4).toList()
        val separatorCount = if (chars.size == 6) 2 else 1
        val availableWidthDp = resources.configuration.screenWidthDp - 20
        val cardWidthDp = minOf(
            52,
            ((availableWidthDp - separatorCount * 26 - chars.size * 4) / chars.size)
        ).coerceAtLeast(40)
        chars.forEachIndexed { index, ch ->
            if (index == 2 || (flipShowSeconds && index == 4)) {
                clockRow.addView(
                    txt(":", 40f, MUTED, true).apply {
                        gravity = Gravity.CENTER
                        setPadding(dp(1), 0, dp(1), dp(8))
                    },
                    LinearLayout.LayoutParams(dp(26), dp(84))
                )
            }
            clockRow.addView(flipDigit(ch.toString()), LinearLayout.LayoutParams(dp(cardWidthDp), dp(84)).apply {
                setMargins(dp(2), 0, dp(2), 0)
            })
        }
        content.addView(clockRow)
        lastFlipDigits = chars.joinToString("")
        gap(content, 14)
        flipPeriodView = txt(initial.second, 13f, ACCENT, true).apply { gravity = Gravity.CENTER }
        content.addView(flipPeriodView)
        gap(content, 8)
        flipDateView = txt(SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date()), 13f, MUTED).apply {
            gravity = Gravity.CENTER
        }
        content.addView(flipDateView)
        gap(content, 28)
        val hint = txt("Tap anywhere to reveal controls", 11f, MUTED).apply { gravity = Gravity.CENTER }
        content.addView(hint)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                if (isLightTheme) intArrayOf(0xFFF7F4FA.toInt(), 0xFFE8E2EE.toInt())
                else intArrayOf(0xFF202427.toInt(), 0xFF111315.toInt())
            ).apply { cornerRadius = dp(20).toFloat(); setStroke(dp(1), BORDER) }
            setPadding(dp(14), dp(13), dp(14), dp(13))
            visibility = if (flipControlsVisible) View.VISIBLE else View.GONE
        }
        val formatRow = row()
        formatRow.addView(btn(if (flip24Hour) "24-hour  ✓" else "12-hour  ✓", true) {
            flip24Hour = !flip24Hour
            settingsPrefs.edit().putBoolean("flip_clock_24_hour", flip24Hour).apply()
            StudyFocusWidgetUpdater.updateAll(this@MainActivity)
            flipTimer()
        }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(5) })
        formatRow.addView(btn(if (flipShowSeconds) "Seconds  ON" else "Seconds  OFF", false) {
            flipShowSeconds = !flipShowSeconds
            settingsPrefs.edit().putBoolean("flip_clock_show_seconds", flipShowSeconds).apply()
            StudyFocusWidgetUpdater.updateAll(this@MainActivity)
            flipTimer()
        }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(5) })
        controls.addView(formatRow)
        gap(controls, 8)
        controls.addView(btn(if (flipFullscreen) "Exit full-screen" else "Enter full-screen", false) {
            applyFlipImmersiveMode(!flipFullscreen)
            flipControlsVisible = true
            flipTimer()
        })
        gap(controls, 7)
        controls.addView(btn("Back to Focus Timer", false) { focusSection = "Timer"; show() })
        val controlParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            setMargins(dp(18), 0, dp(18), dp(22))
        }
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        root.addView(controls, controlParams)
        root.setOnClickListener {
            flipControlsVisible = !flipControlsVisible
            controls.visibility = if (flipControlsVisible) View.VISIBLE else View.GONE
            hint.visibility = if (flipControlsVisible) View.INVISIBLE else View.VISIBLE
        }
        controls.setOnClickListener { /* Keep taps inside the control surface from dismissing it. */ }
        setContentView(root)
        updateFlipClock()
    }

    private fun flipDigit(value: String): FrameLayout {
        val tile = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                if (isLightTheme) intArrayOf(0xDFFFFFFF.toInt(), 0xDDE8E4EC.toInt())
                else intArrayOf(0xD9343A3E.toInt(), 0xD9202427.toInt())
            ).apply { cornerRadius = dp(8).toFloat(); setStroke(dp(1), BORDER) }
            cameraDistance = dp(900).toFloat()
        }
        val number = txt(value, 46f, FG, true).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        tile.addView(number, FrameLayout.LayoutParams(-1, -1))
        val seam = View(this).apply { setBackgroundColor(if (isLightTheme) 0xFFD8D2DE.toInt() else 0xFF111416.toInt()) }
        tile.addView(seam, FrameLayout.LayoutParams(-1, dp(1), Gravity.CENTER))
        tile.tag = number
        flipDigitViews.add(number)
        return tile
    }

    private fun currentFlipTime(): Pair<String, String> {
        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val displayHour = if (flip24Hour) hour else ((hour + 11) % 12) + 1
        val digits = if (flipShowSeconds) {
            String.format(Locale.getDefault(), "%02d%02d%02d", displayHour, now.get(Calendar.MINUTE), now.get(Calendar.SECOND))
        } else {
            String.format(Locale.getDefault(), "%02d%02d", displayHour, now.get(Calendar.MINUTE))
        }
        val period = if (flip24Hour) "" else if (hour < 12) "AM" else "PM"
        return digits to period
    }

    private fun updateFlipClock() {
        if (tab != "Focus" || focusSection != "Flip Clock" || flipDigitViews.isEmpty()) return
        val (digits, period) = currentFlipTime()
        if (digits.length != flipDigitViews.size) {
            flipTimer()
            return
        }
        digits.forEachIndexed { index, digit ->
            val view = flipDigitViews[index]
            if (view.text.toString() != digit.toString()) {
                view.animate().cancel()
                view.animate().rotationX(88f).setDuration(105L).withEndAction {
                    view.text = digit.toString()
                    view.rotationX = -88f
                    view.animate().rotationX(0f).setDuration(115L).start()
                }.start()
            }
        }
        flipPeriodView?.text = period
        flipDateView?.text = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
    }

    private fun calendar() {
        if (selectedCalendarDay == 0L) selectedCalendarDay = StudyCalendarDates.startOfDay(System.currentTimeMillis())
        val allSessions = sessionList().filter { it.seconds > 0 && it.ended >= 0L }
        val selectedDay = StudyCalendarDates.startOfDay(selectedCalendarDay)
        val selectedDayEnd = StudyCalendarDates.addDays(selectedDay, 1)
        val daySessions = allSessions.filter { it.ended >= selectedDay && it.ended < selectedDayEnd }
            .sortedByDescending { it.ended }

        page.addView(sectionSwitch("Month", "Week", calendarMode) { calendarMode = it; show() })
        gap(page, 10)

        val navigation = card(page)
        val controls = row()
        controls.addView(btn("‹", false) {
            selectedCalendarDay = if (calendarMode == "Month") {
                Calendar.getInstance().apply { timeInMillis = selectedDay; set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, -1) }.timeInMillis
            } else StudyCalendarDates.addDays(selectedDay, -7)
            show()
        }, LinearLayout.LayoutParams(dp(44), dp(42)))
        val heading = if (calendarMode == "Month")
            SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(selectedDay))
        else {
            val start = StudyCalendarDates.startOfWeek(selectedDay)
            val end = StudyCalendarDates.addDays(start, 6)
            SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(start)) + " – " +
                SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(end))
        }
        controls.addView(txt(heading, 15f, FG, true).apply { gravity = Gravity.CENTER },
            LinearLayout.LayoutParams(0, -2, 1f))
        controls.addView(btn("Today", false) {
            selectedCalendarDay = StudyCalendarDates.startOfDay(System.currentTimeMillis())
            show()
        }, LinearLayout.LayoutParams(-2, dp(42)))
        controls.addView(btn("›", false) {
            selectedCalendarDay = if (calendarMode == "Month") {
                Calendar.getInstance().apply { timeInMillis = selectedDay; set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, 1) }.timeInMillis
            } else StudyCalendarDates.addDays(selectedDay, 7)
            show()
        }, LinearLayout.LayoutParams(dp(44), dp(42)))
        navigation.addView(controls)
        gap(navigation, 10)

        fun makeDayCell(dayMillis: Long, belongsToVisibleMonth: Boolean): LinearLayout {
            val dayStart = StudyCalendarDates.startOfDay(dayMillis)
            val dayEnd = StudyCalendarDates.addDays(dayStart, 1)
            val count = allSessions.count { it.ended >= dayStart && it.ended < dayEnd }
            val isSelected = dayStart == selectedDay
            val dayNumber = Calendar.getInstance().apply { timeInMillis = dayStart }.get(Calendar.DAY_OF_MONTH)
            return col().apply {
                gravity = Gravity.CENTER
                setPadding(dp(1), dp(5), dp(1), dp(4))
                background = if (isSelected) shape(FIELD) else null
                isClickable = true
                isFocusable = true
                contentDescription = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(dayStart)) +
                    if (count > 0) ", $count study sessions" else ", no study sessions"
                setOnClickListener { selectedCalendarDay = dayStart; show() }
                addView(txt(dayNumber.toString(), 13f, FG, isSelected).apply {
                    gravity = Gravity.CENTER
                    alpha = if (belongsToVisibleMonth) 1f else 0.38f
                })
                addView(txt(if (count > 0) "● $count" else " ", 8f, ACCENT, count > 0).apply {
                    gravity = Gravity.CENTER
                    alpha = if (count > 0) 1f else 0f
                })
            }
        }

        if (calendarMode == "Month") {
            val first = Calendar.getInstance().apply { timeInMillis = selectedDay; set(Calendar.DAY_OF_MONTH, 1) }
            val firstDayOfWeek = first.firstDayOfWeek
            val offset = (first.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek + 7) % 7
            val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)
            val cellCount = if (offset + daysInMonth <= 35) 35 else 42
            val gridStart = StudyCalendarDates.addDays(first.timeInMillis, -offset)
            val weekdayHeader = row()
            (0..6).forEach { index ->
                val weekday = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_WEEK, ((firstDayOfWeek - 1 + index) % 7) + 1)
                }.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault()) ?: ""
                weekdayHeader.addView(txt(weekday.take(2), 10f, MUTED, true).apply { gravity = Gravity.CENTER },
                    LinearLayout.LayoutParams(0, dp(24), 1f))
            }
            navigation.addView(weekdayHeader)
            repeat(cellCount / 7) { weekIndex ->
                val weekRow = row()
                repeat(7) { dayIndex ->
                    val offsetIndex = weekIndex * 7 + dayIndex
                    val dayMillis = StudyCalendarDates.addDays(gridStart, offsetIndex)
                    val inMonth = Calendar.getInstance().apply { timeInMillis = dayMillis }
                        .get(Calendar.MONTH) == first.get(Calendar.MONTH)
                    weekRow.addView(makeDayCell(dayMillis, inMonth),
                        LinearLayout.LayoutParams(0, dp(49), 1f))
                }
                navigation.addView(weekRow)
            }
        } else {
            val weekStart = StudyCalendarDates.startOfWeek(selectedDay)
            val weekRow = row()
            repeat(7) { index ->
                val dayMillis = StudyCalendarDates.addDays(weekStart, index)
                weekRow.addView(makeDayCell(dayMillis, true), LinearLayout.LayoutParams(0, dp(58), 1f))
            }
            navigation.addView(weekRow)
        }

        val daily = card(page)
        daily.addView(txt("DAILY ACTIVITY", 10f, ACCENT, true)); gap(daily, 5)
        daily.addView(txt(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(selectedDay)), 16f, FG, true))
        gap(daily, 8)
        val completedCount = daySessions.count { it.status.equals("COMPLETED", true) }
        val interruptedCount = daySessions.count { it.status.equals("INTERRUPTED", true) }
        val totalSeconds = daySessions.sumOf { it.seconds.toLong() }
        daily.addView(txt("${formatElapsed(totalSeconds * 1000L)} focused · ${daySessions.size} sessions", 12f, MUTED))
        if (daySessions.isNotEmpty()) {
            gap(daily, 5)
            daily.addView(txt("$completedCount completed · $interruptedCount interrupted", 11f, MUTED))
        }
        gap(daily, 12)
        daily.addView(txt("SESSION HISTORY", 10f, ACCENT, true)); gap(daily, 8)
        if (daySessions.isEmpty()) {
            daily.addView(txt("No focus sessions recorded for this date.", 13f, MUTED))
        } else {
            daySessions.forEachIndexed { index, session ->
                val item = col()
                val status = if (session.status.equals("INTERRUPTED", true)) "Interrupted" else "Completed"
                item.addView(txt(session.subject + " · " + formatElapsed(session.seconds * 1000L), 13f, FG, true))
                val timeLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(session.started)) +
                    " – " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(session.ended))
                item.addView(txt("$timeLabel · $status", 10f, MUTED))
                if (session.notes.isNotBlank()) item.addView(txt(session.notes, 11f, MUTED))
                daily.addView(item)
                if (index != daySessions.lastIndex) gap(daily, 10)
            }
        }
    }

    private fun stats() {
        val ts = taskList(); val ss = sessionList()
        val todaySessions = ss.filter { today(it.ended) }
        val startWeek = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val week = ss.filter { it.ended >= startWeek }
        val overview = card(page)
        overview.addView(txt("YOUR STUDY OVERVIEW", 10f, ACCENT, true)); gap(overview, 12)
        val m = row()
        metric(m, (todaySessions.sumOf { it.seconds } / 60).toString() + "m", "Today", ACCENT)
        metric(m, (week.sumOf { it.seconds } / 60).toString() + "m", "This week", GREEN)
        metric(m, ss.size.toString(), "Sessions", if (isLightTheme) 0xFF946000.toInt() else 0xFFFFC979.toInt())
        overview.addView(m)
        addAnalyticsDashboard(ts, ss)
        val done = ts.count { it.done }; val percent = if (ts.isEmpty()) 0 else done * 100 / ts.size
        val progress = card(page)
        progress.addView(txt("TASK COMPLETION", 10f, ACCENT, true)); gap(progress, 8)
        progress.addView(txt(done.toString() + " of " + ts.size + " completed · " + percent + "%", 15f, FG, true)); gap(progress, 8)
        val bar = FrameLayout(this).apply { background = shape(FIELD) }
        if (percent > 0) bar.addView(View(this).apply { background = shape(ACCENT) }, FrameLayout.LayoutParams(dp(260) * percent / 100, dp(8)))
        progress.addView(bar, LinearLayout.LayoutParams(-1, dp(8)))
        val breakdown = card(page)
        breakdown.addView(txt("SUBJECT BREAKDOWN", 10f, ACCENT, true)); gap(breakdown, 8)
        var found = false
        SUBJECTS.forEach { s ->
            val subjectTasks = ts.filter { it.subject == s }
            val mins = ss.filter { it.subject == s }.sumOf { it.seconds } / 60
            if (subjectTasks.isNotEmpty() || mins > 0) {
                found = true; val line = row()
                line.addView(txt(s, 13f, FG, true), LinearLayout.LayoutParams(0, -2, 1f))
                line.addView(txt(subjectTasks.count { it.done }.toString() + "/" + subjectTasks.size + " tasks · " + mins + "m", 11f, MUTED))
                breakdown.addView(line); gap(breakdown, 8)
            }
        }
        if (!found) breakdown.addView(txt("Subject stats will appear here as you study.", 13f, MUTED))
        val recent = card(page)
        recent.addView(txt("RECENT SESSIONS", 10f, ACCENT, true)); gap(recent, 8)
        val last = ss.sortedByDescending { it.ended }.take(8)
        if (last.isEmpty()) recent.addView(txt("No completed focus sessions yet. Start your first one from Focus.", 13f, MUTED))
        last.forEach { s ->
            recent.addView(txt(s.subject + " · " + formatElapsed(s.seconds * 1000L) + if (s.assignment) " · Assignment" else "", 13f, FG, true))
            recent.addView(txt(dtf.format(Date(s.ended)) + " · " + s.status.lowercase().replaceFirstChar { it.uppercase() }, 10f, MUTED)); gap(recent, 8)
        }
        recent.addView(btn("View full session history", false) { tasksSection = "History"; show() })
    }


    private fun addAnalyticsDashboard(tasks: List<Task>, sessions: List<Session>) {
        val summary = StudyAnalyticsCalculator.calculate(
            tasks.map { AnalyticsTask(it.subject, it.done) },
            sessions.map { AnalyticsSession(it.subject, it.seconds, it.ended, it.status) }
        )
        val card = card(page)
        card.addView(txt("STUDY ANALYTICS", 10f, ACCENT, true)); gap(card, 5)
        card.addView(txt("A longer view of your saved study activity.", 12f, MUTED)); gap(card, 12)

        val firstRow = row()
        metric(firstRow, formatElapsed(summary.todaySeconds * 1000L), "Today", ACCENT)
        metric(firstRow, formatElapsed(summary.weekSeconds * 1000L), "This week", GREEN)
        card.addView(firstRow)
        gap(card, 8)
        val secondRow = row()
        metric(secondRow, formatElapsed(summary.monthSeconds * 1000L), "This month", ACCENT)
        metric(secondRow, summary.currentStreakDays.toString() + "d", "Current streak", GREEN)
        card.addView(secondRow)
        gap(card, 12)

        val outcomes = row()
        metric(outcomes, summary.completedSessions.toString(), "Completed", GREEN)
        metric(outcomes, summary.interruptedSessions.toString(), "Interrupted", MUTED)
        metric(outcomes, summary.totalSessions.toString(), "Total sessions", ACCENT)
        card.addView(outcomes)
        gap(card, 12)

        card.addView(txt("LAST 7 DAYS", 10f, ACCENT, true)); gap(card, 8)
        val maxDaily = summary.dailyActivity.maxOfOrNull { it.totalSeconds }?.coerceAtLeast(1L) ?: 1L
        summary.dailyActivity.forEach { day ->
            val line = row()
            line.addView(txt(day.label, 11f, MUTED), LinearLayout.LayoutParams(dp(42), -2))
            val track = FrameLayout(this).apply { background = shape(FIELD) }
            val width = if (day.totalSeconds <= 0L) 0 else
                (resources.displayMetrics.widthPixels - dp(150)) * (day.totalSeconds.toDouble() / maxDaily).toFloat()
                    .toInt().coerceAtLeast(dp(3))
            if (width > 0) track.addView(View(this).apply { background = shape(ACCENT) },
                FrameLayout.LayoutParams(width.coerceAtMost(resources.displayMetrics.widthPixels - dp(150)), dp(7)))
            line.addView(track, LinearLayout.LayoutParams(0, dp(7), 1f).apply { gravity = Gravity.CENTER_VERTICAL })
            line.addView(txt(formatElapsed(day.totalSeconds * 1000L), 10f, MUTED),
                LinearLayout.LayoutParams(dp(58), -2).apply { leftMargin = dp(8) })
            card.addView(line); gap(card, 7)
        }
        gap(card, 6)
        card.addView(txt("SUBJECT FOCUS TIME", 10f, ACCENT, true)); gap(card, 8)
        if (summary.subjectBreakdown.isEmpty()) {
            card.addView(txt("Subject insights will appear after your first focus session.", 12f, MUTED))
        } else {
            summary.subjectBreakdown.forEach { subject ->
                val line = row()
                line.addView(txt(subject.subject, 12f, FG, true), LinearLayout.LayoutParams(0, -2, 1f))
                line.addView(txt(formatElapsed(subject.totalSeconds * 1000L) + " · " + subject.sessionCount + " sessions", 11f, MUTED))
                card.addView(line); gap(card, 7)
            }
        }
        gap(card, 6)
        card.addView(txt("TASKS", 10f, ACCENT, true)); gap(card, 6)
        val taskPercent = if (summary.totalTasks == 0) 0 else summary.completedTasks * 100 / summary.totalTasks
        card.addView(txt("${summary.completedTasks} of ${summary.totalTasks} completed · ${taskPercent}%", 13f, FG, true))
        // card(page) already attaches the analytics card to its parent.
    }

    private fun sessionHistory() {
        val intro = card(page)
        intro.addView(txt("FOCUS SESSION HISTORY", 10f, ACCENT, true)); gap(intro, 6)
        intro.addView(txt("Your completed and interrupted study sessions, stored locally on this device.", 12f, MUTED))
        gap(intro, 10)
        intro.addView(btn("Back to Stats", false) { tasksSection = "Stats"; show() })

        val all = sessionList().sortedByDescending { it.ended }
        val filterCard = card(page)
        filterCard.addView(txt("FILTER BY SUBJECT", 10f, ACCENT, true)); gap(filterCard, 6)
        val subjects = listOf("All subjects") + all.map { it.subject }.distinct().sorted()
        val selected = historySubjectFilter.takeIf { it in subjects } ?: "All subjects"
        val filter = spin(subjects)
        filter.setSelection(subjects.indexOf(selected))
        filter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val value = subjects[position]
                if (historySubjectFilter != value) {
                    historySubjectFilter = value
                    show()
                }
            }
        }
        filterCard.addView(filter)

        val visible = if (selected == "All subjects") all else all.filter { it.subject == selected }
        val list = card(page)
        list.addView(txt("SESSIONS · ${visible.size}", 10f, ACCENT, true)); gap(list, 8)
        if (visible.isEmpty()) {
            list.addView(txt("No sessions match this filter yet.", 13f, MUTED))
        } else visible.forEach { session ->
            list.addView(txt(session.subject + " · " + formatElapsed(session.seconds * 1000L), 14f, FG, true))
            list.addView(txt(session.status.lowercase().replaceFirstChar { it.uppercase() } +
                " · " + dtf.format(Date(session.started)) + " – " + dtf.format(Date(session.ended)), 10f, MUTED))
            if (session.assignment) list.addView(txt("Assignment session", 10f, MUTED))
            if (session.notes.isNotBlank()) {
                gap(list, 4)
                list.addView(txt(session.notes, 12f, FG))
            }
            gap(list, 5)
            list.addView(btn(if (session.notes.isBlank()) "Add note" else "Edit note", false) {
                editSessionNotes(session)
            })
            gap(list, 10)
        }
    }

    private var historySubjectFilter = "All subjects"

    private fun editSessionNotes(session: Session) {
        val input = EditText(this).apply {
            setText(session.notes)
            hint = "Add a note about this session"
            setTextColor(FG)
            setHintTextColor(MUTED)
            minLines = 2
            maxLines = 5
            gravity = Gravity.TOP
            filters = arrayOf(android.text.InputFilter.LengthFilter(2000))
        }
        val padding = dp(12)
        input.setPadding(padding, padding, padding, padding)
        AlertDialog.Builder(this)
            .setTitle("Session note")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val updated = session.copy(notes = input.text.toString().trim())
                if (roomReady) {
                    activityScope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                repository.updateSessionNotes(session.id, updated.notes)
                            }
                            sessionCache = sessionCache.map { if (it.id == session.id) updated else it }.toMutableList()
                            store.saveSessions(sessionCache)
                            show()
                        } catch (error: Exception) {
                            Toast.makeText(this@MainActivity, "Could not save session note: ${error.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    sessionCache = sessionCache.map { if (it.id == session.id) updated else it }.toMutableList()
                    store.saveSessions(sessionCache)
                    show()
                }
            }
            .show()
    }

    private fun settings() {
        // Three compact groups keep related controls together without reducing
        // the touch targets or removing explanatory/safety information.
        val study = card(page)
        study.addView(txt("STUDY & NOTIFICATIONS", 10f, ACCENT, true)); gap(study, 5)
        study.addView(txt("Set your default session and choose which status updates StudyFocus shows.", 11f, MUTED)); gap(study, 8)
        study.addView(btn("Default focus duration · ${defaultFocusMinutes()} min", false) {
            showDefaultFocusDurationDialog()
        })
        gap(study, 5)
        val completionAlertEnabled = settingsPrefs.getBoolean("focus_completion_alert", true)
        study.addView(btn(
            if (completionAlertEnabled) "Focus completion alert · ON" else "Focus completion alert · OFF",
            false
        ) {
            settingsPrefs.edit().putBoolean("focus_completion_alert", !completionAlertEnabled).apply()
            show()
        })
        gap(study, 5)
        val liveTimerEnabled = settingsPrefs.getBoolean("live_timer_notification", false)
        study.addView(btn(
            if (liveTimerEnabled) "Live study-session status · ON" else "Live study-session status · OFF",
            false
        ) { toggleNotificationFeature("timer") })
        gap(study, 5)
        val liveClockEnabled = settingsPrefs.getBoolean("live_clock_notification", false)
        study.addView(btn(
            if (liveClockEnabled) "Persistent Flip Clock status · ON" else "Persistent Flip Clock status · OFF",
            false
        ) { toggleNotificationFeature("clock") })
        gap(study, 6)
        study.addView(txt("Live status appears as an ongoing notification while enabled. Android controls its visibility in the status bar and notification shade.", 10f, MUTED))
        study.addView(txt("HOME-SCREEN WIDGETS", 10f, ACCENT, true).apply { setPadding(0, dp(9), 0, dp(3)) })
        study.addView(txt("Add the StudyFocus Timer or Flip Clock widget from your launcher's widget picker: long-press an empty area, choose Widgets, then select StudyFocus.", 10f, MUTED))

        val personal = card(page)
        personal.addView(txt("PERSONALISATION", 10f, ACCENT, true)); gap(personal, 5)
        personal.addView(txt("Adjust the app's appearance and background.", 11f, MUTED)); gap(personal, 8)
        personal.addView(btn("Theme · " + themeMode, false) { showThemeDialog() })
        gap(personal, 5)
        personal.addView(btn("Choose background image", true) { launchBackgroundPicker() })
        if (settingsPrefs.getString("background_image_uri", null) != null) {
            gap(personal, 5)
            personal.addView(btn("Remove background image", false) {
                settingsPrefs.edit().remove("background_image_uri").apply()
                StudyFocusWidgetUpdater.updateAll(this)
                show()
                Toast.makeText(this, "Default background restored.", Toast.LENGTH_SHORT).show()
            })
            gap(personal, 7)
            val dimLabel = txt("Background dimming · " + settingsPrefs.getInt("background_dim", 42) + "%", 11f, MUTED)
            personal.addView(dimLabel)
            val dimControl = SeekBar(this).apply {
                max = 80
                progress = settingsPrefs.getInt("background_dim", 42).coerceIn(0, 80)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                        dimLabel.text = "Background dimming · $progress%"
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {
                        settingsPrefs.edit().putInt("background_dim", (seekBar?.progress ?: 42).coerceIn(0, 80)).apply()
                        StudyFocusWidgetUpdater.updateAll(this@MainActivity)
                        show()
                    }
                })
            }
            personal.addView(dimControl, LinearLayout.LayoutParams(-1, dp(40)))
        }

        val data = card(page)
        val dataHeading = row().apply { gravity = Gravity.CENTER_VERTICAL }
        dataHeading.addView(txt("DATA & APP", 10f, ACCENT, true), LinearLayout.LayoutParams(0, -2, 1f))
        val privacyInfo = TextView(this).apply {
            text = "i"
            textSize = 17f
            setTextColor(FG)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), FG)
            }
            contentDescription = "Data and privacy information"
            isClickable = true
            isFocusable = true
            setOnClickListener { showPrivacyDialog() }
        }
        dataHeading.addView(privacyInfo, LinearLayout.LayoutParams(dp(36), dp(36)))
        data.addView(dataHeading); gap(data, 5)
        data.addView(txt("Your study data stays on this device. Offline backups include tasks, focus history and portable preferences; notification permissions and background-image files remain device-specific.", 11f, MUTED)); gap(data, 8)
        val dataSummary = row()
        metric(dataSummary, taskCache.size.toString(), "Tasks", PURPLE_LIGHT)
        metric(dataSummary, sessionCache.size.toString(), "Focus sessions", ACCENT)
        data.addView(dataSummary); gap(data, 8)
        val lastBackup = backupPrefs.getLong("last_export_at", 0L)
        data.addView(txt(
            if (lastBackup > 0L) "Last backup exported · " + dtf.format(Date(lastBackup)) else "No backup exported from this installation yet.",
            10f, MUTED
        )); gap(data, 7)
        val backupActions = row().apply { gravity = Gravity.CENTER_VERTICAL }
        backupActions.addView(btn("Export backup ↓", true) { launchBackupExport() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(5) })
        backupActions.addView(btn("Restore backup ↑", false) { launchBackupImport() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(5) })
        data.addView(backupActions); gap(data, 5)
        data.addView(txt("The selected backup is validated and summarized before you confirm. Restoring replaces tasks and focus history; version 2 backups also restore portable preferences.", 10f, MUTED))
        data.addView(txt("ABOUT STUDYFOCUS", 10f, ACCENT, true).apply { setPadding(0, dp(11), 0, dp(5)) })
        data.addView(txt("Installed version · " + displayedReleaseLabel, 11f, MUTED)); gap(data, 7)
        data.addView(btn("Check for updates", true) { checkForUpdates(manual = true) })
        gap(data, 5)
        data.addView(btn("Version history ↗", false) {
            openExternalPage("https://carbonsteel18.github.io/StudyFocus-Public/versions.html", "version history")
        })
        gap(data, 5)
        data.addView(btn("Report a bug / suggest a feature ↗", false) {
            openExternalPage("https://github.com/CarbonSteel18/StudyFocus-Public/issues", "GitHub issues")
        })
        gap(data, 6)
        data.addView(txt("Automatic update checks run when StudyFocus opens, at most once every 24 hours. Updates are never installed without your approval.", 10f, MUTED))
    }

    private fun toggleNotificationFeature(feature: String) {
        val key = if (feature == "timer") "live_timer_notification" else "live_clock_notification"
        val enabled = settingsPrefs.getBoolean(key, false)
        if (!enabled && Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            settingsPrefs.edit().putString("pending_notification_setting", feature).apply()
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 9301)
            return
        }
        settingsPrefs.edit().putBoolean(key, !enabled).apply()
        if (running) {
            if (settingsPrefs.getBoolean("live_timer_notification", false)) {
                LiveStatusService.startTimer(this, subject, timerEndAtMillis)
            } else {
                LiveStatusService.refreshAfterTimer(this)
            }
        } else if (settingsPrefs.getBoolean("live_clock_notification", false)) {
            LiveStatusService.startClock(this)
        } else {
            LiveStatusService.stop(this)
        }
        show()
    }

    @Deprecated("Deprecated in Android API; retained for runtime notification permission result compatibility")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != 9301) return
        val feature = settingsPrefs.getString("pending_notification_setting", null)
        settingsPrefs.edit().remove("pending_notification_setting").apply()
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED && feature != null) {
            val key = if (feature == "timer") "live_timer_notification" else "live_clock_notification"
            settingsPrefs.edit().putBoolean(key, true).apply()
            if (feature == "timer" && running) {
                LiveStatusService.startTimer(this, subject, timerEndAtMillis)
            } else if (feature == "clock" && !running) {
                LiveStatusService.startClock(this)
            }
        } else {
            Toast.makeText(this, "Notification permission was not granted.", Toast.LENGTH_LONG).show()
        }
        show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetTimerAction(intent.action)
    }

    private fun handleWidgetTimerAction(action: String?) {
        when (action) {
            StudyFocusWidgetUpdater.ACTION_TIMER_PAUSE -> if (running) pause()
            StudyFocusWidgetUpdater.ACTION_TIMER_RESUME -> if (!running) start()
        }
    }

    private fun defaultFocusMinutes(): Int =
        settingsPrefs.getInt("default_focus_minutes", 25).coerceIn(15, 60)

    private fun showThemeDialog() {
        val options = arrayOf("Dark", "Light", "System")
        val selected = options.indexOf(themeMode).coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("Appearance")
            .setSingleChoiceItems(options, selected) { dialog, which ->
                val selectedTheme = options[which]
                settingsPrefs.edit().putString("theme_mode", selectedTheme).apply()
                themeMode = selectedTheme
                StudyFocusWidgetUpdater.updateAll(this@MainActivity)
                dialog.dismiss()
                recreate()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDefaultFocusDurationDialog() {
        val values = arrayOf(15, 25, 45, 60)
        val labels = values.map { it.toString() + " minutes" }.toTypedArray()
        val selected = values.indexOf(defaultFocusMinutes()).coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("Default focus duration")
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                settingsPrefs.edit().putInt("default_focus_minutes", values[which]).apply()
                dialog.dismiss()
                Toast.makeText(this, "Saved. This applies to your next new focus session.", Toast.LENGTH_LONG).show()
                show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showPrivacyDialog() {
        AlertDialog.Builder(this)
            .setTitle("Data & Privacy")
            .setMessage("Your tasks and focus history are stored locally on this device. StudyFocus does not sync this information to an online account. Offline backups are saved only to a location you choose.")
            .setPositiveButton("Got it", null)
            .show()
    }

    private fun openExternalPage(url: String, label: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "Couldn't open " + label + ".", Toast.LENGTH_LONG).show()
        }
    }

    private var updateCheckInProgress = false

    private fun checkForUpdates(manual: Boolean) {
        if (running) {
            if (manual) Toast.makeText(this, "Finish or pause your focus session before checking for updates.", Toast.LENGTH_LONG).show()
            return
        }
        if (updateCheckInProgress) return
        updateCheckInProgress = true
        if (manual) Toast.makeText(this, "Checking for updates…", Toast.LENGTH_SHORT).show()

        activityScope.launch {
            val result = UpdateChecker.check(this@MainActivity, force = manual)
            updateCheckInProgress = false
            when (result) {
                is UpdateCheckResult.Available -> showUpdateDialog(result)
                UpdateCheckResult.UpToDate -> {
                    if (manual) Toast.makeText(this@MainActivity, "You're using the latest version.", Toast.LENGTH_LONG).show()
                }
                UpdateCheckResult.Cooldown -> {
                    if (manual) Toast.makeText(this@MainActivity, "Please try again in a little while.", Toast.LENGTH_LONG).show()
                }
                is UpdateCheckResult.Failed -> {
                    if (manual) Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showUpdateDialog(update: UpdateCheckResult.Available) {
        releaseNotesUpdate = update
        releaseNotesPageOpen = true
        show()
    }

    private fun releaseNotesPage() {
        val update = releaseNotesUpdate ?: run {
            releaseNotesPageOpen = false
            show()
            return
        }
        val intro = card(page)
        intro.addView(txt("STUDYFOCUS UPDATE", 10f, ACCENT, true))
        gap(intro, 7)
        intro.addView(txt(update.releaseName.ifBlank { "StudyFocus update" }, 22f, FG, true))
        gap(intro, 5)
        intro.addView(txt("Version v${update.version}", 12f, MUTED))
        gap(intro, 12)
        intro.addView(txt("A closer look at what's changed in this release.", 13f, FG))

        val notesCard = card(page)
        notesCard.addView(txt("RELEASE NOTES", 10f, ACCENT, true))
        gap(notesCard, 9)
        if (update.notes.isBlank()) {
            notesCard.addView(txt("This release does not include published release notes.", 13f, MUTED))
        } else {
            addFormattedReleaseNotes(notesCard, update.notes)
        }

        val backup = card(page)
        backup.addView(txt("Before you update", 16f, FG, true))
        gap(backup, 5)
        backup.addView(txt("As a precaution, export a backup from Settings → Backup & Restore before installing the new version.", 12f, MUTED))

        val actions = card(page)
        actions.addView(btn(if (update.apkUrl != null) "Download update" else "View release on GitHub", true) {
            openExternalPage(update.apkUrl ?: update.releaseUrl, "GitHub release")
        })
        gap(actions, 7)
        actions.addView(btn("Maybe later", false) {
            releaseNotesPageOpen = false
            releaseNotesUpdate = null
            show()
        })
        gap(actions, 7)
        actions.addView(btn("View full version history  ↗", false) {
            openExternalPage("https://carbonsteel18.github.io/StudyFocus-Public/versions.html", "version history")
        })
    }

    private fun addFormattedReleaseNotes(container: LinearLayout, markdown: String) {
        var inCodeBlock = false
        markdown.replace("\r\n", "\n").replace('\r', '\n').lines().forEach { sourceLine ->
            val line = sourceLine.trim()
            if (line.startsWith("```")) {
                inCodeBlock = !inCodeBlock
                return@forEach
            }
            if (line.isBlank() || line == "---" || line == "***") {
                if (line.isBlank()) gap(container, 4)
                return@forEach
            }

            val headingLevel = line.takeWhile { it == '#' }.length
            if (headingLevel > 0 && line.drop(headingLevel).startsWith(" ")) {
                gap(container, 5)
                container.addView(txt(line.drop(headingLevel).trim(), if (headingLevel == 1) 18f else 15f, FG, true))
                gap(container, 3)
                return@forEach
            }

            val numbered = Regex("^\\d+[.)]\\s+").find(line)
            val bullet = line.startsWith("- ") || line.startsWith("* ") || numbered != null
            val body = when {
                line.startsWith("- ") || line.startsWith("* ") -> line.drop(2)
                numbered != null -> line.removeRange(numbered.range)
                else -> line.removePrefix("> ").let { if (inCodeBlock) it else it }
            }
            val textView = txt(markdownInlineText(body), 13f, if (line.startsWith("> ")) MUTED else FG)
            textView.setLineSpacing(dp(2).toFloat(), 1f)
            if (bullet) {
                val item = row().apply { gravity = Gravity.TOP }
                item.addView(txt("•", 16f, ACCENT, true), LinearLayout.LayoutParams(dp(18), -2))
                item.addView(textView, LinearLayout.LayoutParams(0, -2, 1f))
                container.addView(item)
            } else {
                container.addView(textView)
            }
            gap(container, 5)
        }
    }

    private fun markdownInlineText(markdown: String): CharSequence {
        val source = markdown
            .replace(Regex("\\[([^\\]]+)\\]\\(https?://[^)]+\\)"), "$1")
            .replace("`", "")
        val output = SpannableStringBuilder()
        val boldPattern = Regex("\\*\\*(.+?)\\*\\*")
        var cursor = 0
        boldPattern.findAll(source).forEach { match ->
            output.append(source.substring(cursor, match.range.first))
            val start = output.length
            output.append(match.groupValues[1])
            output.setSpan(StyleSpan(Typeface.BOLD), start, output.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            cursor = match.range.last + 1
        }
        output.append(source.substring(cursor))
        return output
    }

    private fun launchApp(packageName: String, label: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, label + " is not installed", Toast.LENGTH_SHORT).show()
    }
    private fun today(time: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = time }; val b = Calendar.getInstance()
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
