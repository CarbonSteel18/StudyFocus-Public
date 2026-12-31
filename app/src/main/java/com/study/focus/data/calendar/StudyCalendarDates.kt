package com.study.focus.data.calendar

import java.util.Calendar
import java.util.TimeZone

/** Local-calendar date arithmetic shared by the StudyFocus calendar UI and tests. */
object StudyCalendarDates {
    fun startOfDay(timestamp: Long, timeZone: TimeZone = TimeZone.getDefault()): Long =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun addDays(timestamp: Long, days: Int, timeZone: TimeZone = TimeZone.getDefault()): Long =
        Calendar.getInstance(timeZone).apply {
            timeInMillis = startOfDay(timestamp, timeZone)
            add(Calendar.DAY_OF_YEAR, days)
        }.timeInMillis

    fun startOfWeek(
        timestamp: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        firstDayOfWeek: Int = Calendar.getInstance(timeZone).firstDayOfWeek
    ): Long =
        Calendar.getInstance(timeZone).apply {
            this.firstDayOfWeek = firstDayOfWeek
            timeInMillis = startOfDay(timestamp, timeZone)
            val offset = (get(Calendar.DAY_OF_WEEK) - this.firstDayOfWeek + 7) % 7
            add(Calendar.DAY_OF_YEAR, -offset)
        }.timeInMillis
}
