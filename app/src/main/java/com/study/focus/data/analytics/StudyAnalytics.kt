package com.study.focus.data.analytics

import java.util.Calendar
import java.util.TimeZone

data class AnalyticsTask(val subject: String, val isCompleted: Boolean)

data class AnalyticsSession(
    val subject: String,
    val durationSeconds: Int,
    val endedAtMillis: Long,
    val status: String
)

data class DailyStudyActivity(
    val dayStartMillis: Long,
    val label: String,
    val totalSeconds: Long,
    val completedSessions: Int,
    val interruptedSessions: Int
)

data class SubjectStudyActivity(
    val subject: String,
    val totalSeconds: Long,
    val sessionCount: Int
)

data class StudyAnalyticsSummary(
    val todaySeconds: Long,
    val weekSeconds: Long,
    val monthSeconds: Long,
    val totalSeconds: Long,
    val totalSessions: Int,
    val completedSessions: Int,
    val interruptedSessions: Int,
    val currentStreakDays: Int,
    val completedTasks: Int,
    val totalTasks: Int,
    val dailyActivity: List<DailyStudyActivity>,
    val subjectBreakdown: List<SubjectStudyActivity>
)

/** Pure, local-time analytics derived from persisted tasks and focus sessions. */
object StudyAnalyticsCalculator {
    fun calculate(
        tasks: List<AnalyticsTask>,
        sessions: List<AnalyticsSession>,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): StudyAnalyticsSummary {
        val todayStart = startOfDay(nowMillis, timeZone)
        val weekStart = Calendar.getInstance(timeZone).apply {
            timeInMillis = todayStart
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        }.timeInMillis
        val monthStart = Calendar.getInstance(timeZone).apply {
            timeInMillis = todayStart
            set(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

        val validSessions = sessions.filter { it.durationSeconds > 0 && it.endedAtMillis >= 0L }
        fun secondsWhere(predicate: (AnalyticsSession) -> Boolean): Long =
            validSessions.filter(predicate).sumOf { it.durationSeconds.toLong() }

        val completed = validSessions.count { it.status.equals("COMPLETED", true) }
        val interrupted = validSessions.count { it.status.equals("INTERRUPTED", true) }
        val dayStarts = (6 downTo 0).map { offset ->
            Calendar.getInstance(timeZone).apply {
                timeInMillis = todayStart
                add(Calendar.DAY_OF_YEAR, -offset)
            }.timeInMillis
        }
        val dayFormat = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
        val daily = dayStarts.mapIndexed { index, start ->
            val end = if (index == dayStarts.lastIndex) startOfNextDay(start, timeZone)
                else dayStarts[index + 1]
            val daySessions = validSessions.filter { it.endedAtMillis >= start && it.endedAtMillis < end }
            DailyStudyActivity(
                dayStartMillis = start,
                label = dayFormat.format(java.util.Date(start)),
                totalSeconds = daySessions.sumOf { it.durationSeconds.toLong() },
                completedSessions = daySessions.count { it.status.equals("COMPLETED", true) },
                interruptedSessions = daySessions.count { it.status.equals("INTERRUPTED", true) }
            )
        }

        var streak = 0
        var cursor = todayStart
        val activeDays = validSessions.map { startOfDay(it.endedAtMillis, timeZone) }.toSet()
        while (cursor in activeDays) {
            streak++
            cursor = Calendar.getInstance(timeZone).apply {
                timeInMillis = cursor
                add(Calendar.DAY_OF_YEAR, -1)
            }.timeInMillis
        }

        val subjectBreakdown = validSessions
            .groupBy { it.subject.ifBlank { "General" } }
            .map { (subject, entries) ->
                SubjectStudyActivity(subject, entries.sumOf { it.durationSeconds.toLong() }, entries.size)
            }
            .sortedWith(compareByDescending<SubjectStudyActivity> { it.totalSeconds }.thenBy { it.subject })

        return StudyAnalyticsSummary(
            todaySeconds = secondsWhere { it.endedAtMillis >= todayStart },
            weekSeconds = secondsWhere { it.endedAtMillis >= weekStart },
            monthSeconds = secondsWhere { it.endedAtMillis >= monthStart },
            totalSeconds = validSessions.sumOf { it.durationSeconds.toLong() },
            totalSessions = validSessions.size,
            completedSessions = completed,
            interruptedSessions = interrupted,
            currentStreakDays = streak,
            completedTasks = tasks.count { it.isCompleted },
            totalTasks = tasks.size,
            dailyActivity = daily,
            subjectBreakdown = subjectBreakdown
        )
    }

    private fun startOfDay(timestamp: Long, timeZone: TimeZone): Long =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun startOfNextDay(timestamp: Long, timeZone: TimeZone): Long =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = timestamp
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
}
