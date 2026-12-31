package com.study.focus.data.calendar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class StudyCalendarDatesTest {
    private val utc = TimeZone.getTimeZone("UTC")

    private fun at(year: Int, month: Int, day: Int, hour: Int = 12): Long =
        Calendar.getInstance(utc).apply {
            set(year, month - 1, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun startOfDayUsesLocalMidnight() {
        val result = Calendar.getInstance(utc).apply {
            timeInMillis = StudyCalendarDates.startOfDay(at(2027, 1, 4, 18), utc)
        }
        assertEquals(2027, result.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, result.get(Calendar.MONTH))
        assertEquals(4, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, result.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun addDaysMovesAcrossMonthAndYearBoundaries() {
        val result = Calendar.getInstance(utc).apply {
            timeInMillis = StudyCalendarDates.addDays(at(2026, 12, 31), 1, utc)
        }
        assertEquals(2027, result.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, result.get(Calendar.MONTH))
        assertEquals(1, result.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun weekStartsOnConfiguredFirstDayOfWeek() {
        val mondayFirst = TimeZone.getTimeZone("UTC")
        val calendar = Calendar.getInstance(mondayFirst).apply { firstDayOfWeek = Calendar.MONDAY }
        val result = Calendar.getInstance(mondayFirst).apply {
            firstDayOfWeek = calendar.firstDayOfWeek
            timeInMillis = StudyCalendarDates.startOfWeek(at(2027, 1, 6), mondayFirst, Calendar.MONDAY)
        }
        assertEquals(Calendar.MONDAY, result.get(Calendar.DAY_OF_WEEK))
        assertEquals(4, result.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun addDaysUsesCalendarArithmeticAcrossDaylightSavingChanges() {
        val newYork = TimeZone.getTimeZone("America/New_York")
        val beforeDst = Calendar.getInstance(newYork).apply {
            set(2027, Calendar.MARCH, 13, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val nextDay = Calendar.getInstance(newYork).apply {
            timeInMillis = StudyCalendarDates.addDays(beforeDst, 1, newYork)
        }
        assertEquals(14, nextDay.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, nextDay.get(Calendar.HOUR_OF_DAY))
    }
}
