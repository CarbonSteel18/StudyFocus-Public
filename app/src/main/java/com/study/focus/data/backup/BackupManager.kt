package com.study.focus.data.backup

import com.study.focus.data.database.FocusSessionEntity
import com.study.focus.data.database.StudyFocusDao
import com.study.focus.data.database.TaskEntity
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Versioned offline backup format.
 *
 * Parsing and validation are deliberately separate from database writes so the
 * UI can show a restore preview before the user confirms replacement.
 */
object BackupManager {
    private const val FORMAT = "studyfocus-backup"
    private const val CURRENT_VERSION = 3
    private const val LEGACY_VERSION = 1
    private const val PREVIOUS_VERSION = 2
    private const val MAX_BACKUP_CHARS = 10 * 1024 * 1024
    private const val MAX_TASKS = 10_000
    private const val MAX_SESSIONS = 500

    data class BackupSettings(
        val themeMode: String = "Dark",
        val defaultFocusMinutes: Int = 25,
        val flipClock24Hour: Boolean = true,
        val flipClockShowSeconds: Boolean = true,
        val focusCompletionAlert: Boolean = true,
        val backgroundDim: Int = 42
    )

    data class ParsedBackup internal constructor(
        val sourceVersion: Int,
        val createdAtMillis: Long,
        val tasks: List<TaskEntity>,
        val sessions: List<FocusSessionEntity>,
        /** Null for v1 backups, which did not contain portable settings. */
        val settings: BackupSettings?
    )

    data class RestoreReport(
        val taskCount: Int,
        val sessionCount: Int,
        val sourceVersion: Int,
        val settings: BackupSettings?
    )

    fun createBackup(
        tasks: List<TaskEntity>,
        sessions: List<FocusSessionEntity>,
        createdAtMillis: Long = System.currentTimeMillis(),
        settings: BackupSettings = BackupSettings()
    ): String {
        require(tasks.size <= MAX_TASKS) { "Too many tasks to export." }
        require(sessions.size <= MAX_SESSIONS) {
            "Focus history exceeds the $MAX_SESSIONS-session backup limit."
        }
        validateSettings(settings)

        val root = JSONObject()
            .put("format", FORMAT)
            .put("version", CURRENT_VERSION)
            .put("createdAtMillis", createdAtMillis.coerceAtLeast(0L))
            .put("tasks", JSONArray().apply {
                tasks.forEach { task ->
                    put(JSONObject()
                        .put("id", task.id)
                        .put("title", task.title)
                        .put("subject", task.subject)
                        .put("priority", task.priority)
                        .put("dueAtMillis", task.dueAtMillis)
                        .put("isDone", task.isDone)
                        .put("recurrence", task.recurrence)
                        .put("recurrenceInterval", task.recurrenceInterval)
                        .put("subtasksJson", task.subtasksJson))
                }
            })
            .put("sessions", JSONArray().apply {
                sessions.sortedByDescending { it.endedAtMillis }.forEach { session ->
                    put(JSONObject()
                        .put("id", session.id)
                        .put("subject", session.subject)
                        .put("durationSeconds", session.durationSeconds)
                        .put("endedAtMillis", session.endedAtMillis)
                        .put("isAssignment", session.isAssignment)
                        .put("startedAtMillis", session.startedAtMillis)
                        .put("status", session.status)
                        .put("notes", session.notes))
                }
            })
            .put("settings", JSONObject()
                .put("themeMode", settings.themeMode)
                .put("defaultFocusMinutes", settings.defaultFocusMinutes)
                .put("flipClock24Hour", settings.flipClock24Hour)
                .put("flipClockShowSeconds", settings.flipClockShowSeconds)
                .put("focusCompletionAlert", settings.focusCompletionAlert)
                .put("backgroundDim", settings.backgroundDim))

        val json = root.toString(2)
        require(json.length <= MAX_BACKUP_CHARS) { "Backup is too large to export." }
        return json
    }

    /** Fully validates and normalizes a backup without changing local data. */
    fun parseBackup(raw: String): ParsedBackup {
        require(raw.isNotBlank()) { "The selected backup file is empty." }
        require(raw.length <= MAX_BACKUP_CHARS) { "The selected backup file is too large." }
        val root = try {
            JSONObject(raw)
        } catch (error: JSONException) {
            throw IllegalArgumentException("This file is not a valid StudyFocus backup.", error)
        }

        require(requiredString(root, "format", "backup") == FORMAT) {
            "This file was not created by StudyFocus."
        }
        val version = requiredInt(root, "version", "backup")
        require(version == LEGACY_VERSION || version == PREVIOUS_VERSION || version == CURRENT_VERSION) {
            "Backup version $version is not supported by this app."
        }
        val createdAt = if (root.has("createdAtMillis")) {
            requiredLong(root, "createdAtMillis", "backup")
        } else {
            0L
        }
        require(createdAt >= 0L) { "The backup has an invalid creation date." }

        val taskArray = root.optJSONArray("tasks")
            ?: throw IllegalArgumentException("The backup is missing its task list.")
        val sessionArray = root.optJSONArray("sessions")
            ?: throw IllegalArgumentException("The backup is missing its focus-session list.")
        require(taskArray.length() <= MAX_TASKS) { "The backup contains too many tasks." }
        require(sessionArray.length() <= MAX_SESSIONS) {
            "The backup contains more than $MAX_SESSIONS focus sessions."
        }

        val tasks = ArrayList<TaskEntity>(taskArray.length())
        val taskIds = HashSet<Long>()
        for (index in 0 until taskArray.length()) {
            val label = "task ${index + 1}"
            val item = taskArray.optJSONObject(index)
                ?: throw IllegalArgumentException("Task entry ${index + 1} is invalid.")
            val id = requiredLong(item, "id", label)
            val title = requiredString(item, "title", label).trim()
            val subject = optionalString(item, "subject", "General", label).trim().ifBlank { "General" }
            val priority = requiredInt(item, "priority", label)
            val dueAt = requiredLong(item, "dueAtMillis", label)
            val isDone = requiredBoolean(item, "isDone", label)
            val recurrence = optionalString(item, "recurrence", "NONE", label).uppercase()
            val recurrenceInterval = if (item.has("recurrenceInterval")) requiredInt(item, "recurrenceInterval", label) else 1
            val subtasksJson = optionalString(item, "subtasksJson", "[]", label)
            require(id > 0L && taskIds.add(id)) { "Task IDs must be unique positive numbers." }
            require(title.isNotEmpty() && title.length <= 500) {
                "Task ${index + 1} has an invalid title."
            }
            require(subject.length <= 100) { "Task ${index + 1} has an invalid subject." }
            require(priority in 1..3) { "Task ${index + 1} has an invalid priority." }
            require(dueAt >= 0L) { "Task ${index + 1} has an invalid due date." }
            require(recurrence in setOf("NONE", "DAILY", "WEEKLY", "MONTHLY")) {
                "Task ${index + 1} has an invalid recurrence rule."
            }
            require(recurrenceInterval in 1..30) { "Task ${index + 1} has an invalid recurrence interval." }
            require(subtasksJson.length <= 20_000) { "Task ${index + 1} checklist is too large." }
            try { require(JSONArray(subtasksJson).length() <= 30) } catch (_: Exception) {
                throw IllegalArgumentException("Task ${index + 1} has an invalid checklist.")
            }
            tasks += TaskEntity(id, title, subject, priority, dueAt, isDone, recurrence, recurrenceInterval, subtasksJson)
        }

        val sessions = ArrayList<FocusSessionEntity>(sessionArray.length())
        val sessionIds = HashSet<String>()
        for (index in 0 until sessionArray.length()) {
            val label = "focus session ${index + 1}"
            val item = sessionArray.optJSONObject(index)
                ?: throw IllegalArgumentException("Focus session ${index + 1} is invalid.")
            val id = requiredString(item, "id", label).trim()
            val subject = optionalString(item, "subject", "General", label).trim().ifBlank { "General" }
            val seconds = requiredInt(item, "durationSeconds", label)
            val endedAt = requiredLong(item, "endedAtMillis", label)
            val isAssignment = requiredBoolean(item, "isAssignment", label)
            require(id.isNotEmpty() && id.length <= 200 && sessionIds.add(id)) {
                "Focus-session IDs must be unique, non-empty and valid."
            }
            require(subject.length <= 100) { "Focus session ${index + 1} has an invalid subject." }
            require(seconds >= 0) { "Focus session ${index + 1} has an invalid duration." }
            require(endedAt >= 0L) { "Focus session ${index + 1} has an invalid end time." }

            val startedAt = if (item.has("startedAtMillis")) {
                requiredLong(item, "startedAtMillis", label)
            } else {
                (endedAt - seconds * 1000L).coerceAtLeast(0L)
            }
            val status = optionalString(item, "status", "COMPLETED", label).uppercase()
            val notes = optionalString(item, "notes", "", label)
            require(startedAt in 0L..endedAt) {
                "Focus session ${index + 1} has an invalid start time."
            }
            require(status == "COMPLETED" || status == "INTERRUPTED") {
                "Focus session ${index + 1} has an invalid status."
            }
            require(notes.length <= 2000) {
                "Focus session ${index + 1} has notes that are too long."
            }
            sessions += FocusSessionEntity(
                id, subject, seconds, endedAt, isAssignment, startedAt, status, notes
            )
        }

        val settings = if (version >= PREVIOUS_VERSION) {
            val item = root.optJSONObject("settings")
                ?: throw IllegalArgumentException("The backup is missing its settings section.")
            BackupSettings(
                themeMode = requiredString(item, "themeMode", "settings"),
                defaultFocusMinutes = requiredInt(item, "defaultFocusMinutes", "settings"),
                flipClock24Hour = requiredBoolean(item, "flipClock24Hour", "settings"),
                flipClockShowSeconds = requiredBoolean(item, "flipClockShowSeconds", "settings"),
                focusCompletionAlert = requiredBoolean(item, "focusCompletionAlert", "settings"),
                backgroundDim = requiredInt(item, "backgroundDim", "settings")
            ).also(::validateSettings)
        } else {
            null
        }

        return ParsedBackup(version, createdAt, tasks, sessions, settings)
    }

    /** Replaces both Room tables only after the complete document has passed validation. */
    suspend fun restoreBackup(parsed: ParsedBackup, dao: StudyFocusDao): RestoreReport {
        dao.replaceAllData(parsed.tasks, parsed.sessions)
        return RestoreReport(
            parsed.tasks.size,
            parsed.sessions.size,
            parsed.sourceVersion,
            parsed.settings
        )
    }

    /** Compatibility convenience for callers that do not need a pre-restore preview. */
    suspend fun restoreBackup(raw: String, dao: StudyFocusDao): RestoreReport =
        restoreBackup(parseBackup(raw), dao)

    private fun validateSettings(settings: BackupSettings) {
        require(settings.themeMode in setOf("Dark", "Light", "System")) {
            "The backup contains an unsupported theme setting."
        }
        require(settings.defaultFocusMinutes in setOf(15, 25, 45, 60)) {
            "The backup contains an unsupported default focus duration."
        }
        require(settings.backgroundDim in 0..80) {
            "The backup contains an invalid background dimming value."
        }
    }

    private fun requiredString(item: JSONObject, key: String, label: String): String {
        require(item.has(key) && !item.isNull(key)) { "$label is missing $key." }
        val value = try {
            item.get(key)
        } catch (error: JSONException) {
            throw IllegalArgumentException("$label has an invalid $key.", error)
        }
        require(value is String) { "$label has an invalid $key." }
        return value
    }

    private fun optionalString(item: JSONObject, key: String, fallback: String, label: String): String =
        if (!item.has(key)) fallback else requiredString(item, key, label)

    private fun requiredBoolean(item: JSONObject, key: String, label: String): Boolean {
        require(item.has(key) && !item.isNull(key)) { "$label is missing $key." }
        val value = try {
            item.get(key)
        } catch (error: JSONException) {
            throw IllegalArgumentException("$label has an invalid $key.", error)
        }
        require(value is Boolean) { "$label has an invalid $key." }
        return value
    }

    private fun requiredLong(item: JSONObject, key: String, label: String): Long {
        require(item.has(key) && !item.isNull(key)) { "$label is missing $key." }
        val value = try {
            item.get(key)
        } catch (error: JSONException) {
            throw IllegalArgumentException("$label has an invalid $key.", error)
        }
        require(value is Number) { "$label has an invalid $key." }
        return value.toString().toLongOrNull()
            ?: throw IllegalArgumentException("$label has an invalid $key.")
    }

    private fun requiredInt(item: JSONObject, key: String, label: String): Int {
        val value = requiredLong(item, key, label)
        require(value in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) {
            "$label has an invalid $key."
        }
        return value.toInt()
    }
}
