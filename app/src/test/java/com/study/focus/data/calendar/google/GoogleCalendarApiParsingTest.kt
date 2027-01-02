package com.study.focus.data.calendar.google

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.json.JSONObject

@RunWith(RobolectricTestRunner::class)
class GoogleCalendarApiParsingTest {
    private val api = GoogleCalendarApi({ "test-token" })

    @Test
    fun eventParserPreservesDateTimeAndMetadata() {
        val json = JSONObject(
            """{"id":"evt-1","etag":"\"v2\"","summary":"Physics","description":"Mechanics","status":"confirmed","htmlLink":"https://calendar.google.com/event?x=1","start":{"dateTime":"2027-01-03T09:00:00+05:30"},"end":{"dateTime":"2027-01-03T10:00:00+05:30"}}"""
        )
        val event = api.parseEvent(json)
        assertEquals("evt-1", event.id)
        assertEquals("Physics", event.summary)
        assertEquals("Mechanics", event.description)
        assertEquals("2027-01-03T09:00:00+05:30", event.start)
        assertEquals("2027-01-03T10:00:00+05:30", event.end)
        assertEquals("confirmed", event.status)
        assertEquals("https://calendar.google.com/event?x=1", event.htmlLink)
    }

    @Test
    fun allDayEventUsesDateFields() {
        val json = JSONObject(
            """{"id":"evt-2","summary":"Revision","start":{"date":"2027-01-03"},"end":{"date":"2027-01-04"}}"""
        )
        val event = api.parseEvent(json)
        assertEquals("2027-01-03", event.start)
        assertEquals("2027-01-04", event.end)
        assertNull(event.etag)
    }
}
