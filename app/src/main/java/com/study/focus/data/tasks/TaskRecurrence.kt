package com.study.focus.data.tasks

import java.util.Calendar
import java.util.TimeZone

/** Computes the next occurrence using local calendar arithmetic (DST-safe). */
object TaskRecurrence {
    fun nextDueAtMillis(dueAtMillis: Long, recurrence: String, interval: Int = 1, timeZone: TimeZone = TimeZone.getDefault()): Long {
        require(interval in 1..30) { "Recurrence interval must be between 1 and 30." }
        if (dueAtMillis <= 0L || recurrence == "NONE") return dueAtMillis
        val field = when (recurrence.uppercase()) {
            "DAILY" -> Calendar.DAY_OF_YEAR
            "WEEKLY" -> Calendar.WEEK_OF_YEAR
            "MONTHLY" -> Calendar.MONTH
            else -> throw IllegalArgumentException("Unsupported recurrence rule.")
        }
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = dueAtMillis
            add(field, interval)
        }.timeInMillis
    }
}