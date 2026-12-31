package com.study.focus.data.tasks

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class TaskRecurrenceTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private fun date(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance(utc).apply { set(year, month - 1, day, 23, 59, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis

    @Test fun dailyRecurrenceAdvancesOneLocalCalendarDay() {
        val start = date(2026, 12, 31)
        val next = TaskRecurrence.nextDueAtMillis(start, "DAILY", timeZone = utc)
        assertEquals(date(2027, 1, 1), next)
    }

    @Test fun weeklyAndMonthlyRecurrenceUseCalendarUnits() {
        assertEquals(date(2027, 1, 7), TaskRecurrence.nextDueAtMillis(date(2026, 12, 31), "WEEKLY", timeZone = utc))
        assertEquals(date(2027, 1, 31), TaskRecurrence.nextDueAtMillis(date(2026, 12, 31), "MONTHLY", timeZone = utc))
    }

    @Test fun noDueDateRemainsUnscheduled() {
        assertEquals(0L, TaskRecurrence.nextDueAtMillis(0L, "DAILY", timeZone = utc))
    }
}