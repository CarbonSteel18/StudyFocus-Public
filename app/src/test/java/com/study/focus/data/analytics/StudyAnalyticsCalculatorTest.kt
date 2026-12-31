package com.study.focus.data.analytics

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class StudyAnalyticsCalculatorTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private fun at(year: Int, month: Int, day: Int, hour: Int = 12): Long =
        Calendar.getInstance(utc).apply {
            set(year, month - 1, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun calculatesTodayWeekMonthAndSubjectTotals() {
        val now = at(2026, 12, 31)
        val sessions = listOf(
            AnalyticsSession("Physics", 1800, at(2026, 12, 31, 10), "COMPLETED"),
            AnalyticsSession("Chemistry", 900, at(2026, 12, 30), "INTERRUPTED"),
            AnalyticsSession("Physics", 600, at(2026, 12, 1), "COMPLETED"),
            AnalyticsSession("Mathematics", 1200, at(2026, 11, 30), "COMPLETED")
        )
        val result = StudyAnalyticsCalculator.calculate(
            listOf(AnalyticsTask("Physics", true), AnalyticsTask("Chemistry", false)),
            sessions, now, utc
        )
        assertEquals(1800L, result.todaySeconds)
        assertEquals(2700L, result.weekSeconds)
        assertEquals(3300L, result.monthSeconds)
        assertEquals(4500L, result.totalSeconds)
        assertEquals(3, result.completedSessions)
        assertEquals(1, result.interruptedSessions)
        assertEquals(1, result.completedTasks)
        assertEquals(2, result.totalTasks)
        assertEquals("Physics", result.subjectBreakdown.first().subject)
        assertEquals(7, result.dailyActivity.size)
    }

    @Test
    fun streakCountsConsecutiveLocalCalendarDaysIncludingToday() {
        val now = at(2026, 12, 31)
        val sessions = listOf(
            AnalyticsSession("Physics", 60, at(2026, 12, 31), "COMPLETED"),
            AnalyticsSession("Physics", 60, at(2026, 12, 30), "INTERRUPTED"),
            AnalyticsSession("Physics", 60, at(2026, 12, 29), "COMPLETED"),
            AnalyticsSession("Physics", 60, at(2026, 12, 27), "COMPLETED")
        )
        assertEquals(3, StudyAnalyticsCalculator.calculate(emptyList(), sessions, now, utc).currentStreakDays)
    }

    @Test
    fun noStudyTodayMeansCurrentStreakIsZeroAndEmptyDaysRemainVisible() {
        val now = at(2026, 12, 31)
        val sessions = listOf(AnalyticsSession("Physics", 120, at(2026, 12, 30), "COMPLETED"))
        val result = StudyAnalyticsCalculator.calculate(emptyList(), sessions, now, utc)
        assertEquals(0, result.currentStreakDays)
        assertEquals(0L, result.dailyActivity.last().totalSeconds)
        assertEquals(1, result.totalSessions)
    }

    @Test
    fun ignoresZeroDurationSessionsAndKeepsSubjectOrderingDeterministic() {
        val now = at(2026, 12, 31)
        val sessions = listOf(
            AnalyticsSession("Chemistry", 600, now, "COMPLETED"),
            AnalyticsSession("Physics", 600, now, "COMPLETED"),
            AnalyticsSession("General", 0, now, "INTERRUPTED")
        )
        val result = StudyAnalyticsCalculator.calculate(emptyList(), sessions, now, utc)
        assertEquals(2, result.totalSessions)
        assertEquals(listOf("Chemistry", "Physics"), result.subjectBreakdown.map { it.subject })
    }
}
