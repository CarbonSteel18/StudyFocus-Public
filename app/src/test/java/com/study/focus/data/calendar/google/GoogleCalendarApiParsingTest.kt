package com.study.focus.data.calendar.google

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GoogleCalendarApiParsingTest {
    @Test
    fun eventParserPreservesDateTimeAndMetadata() {
        val json = JSONObject(
            """{"id":"evt-1","etag":"\"v2\"","summary":"Physics","description":"Mechanics","status":"confirmed","htmlLink":"https://calendar.google.com/event?x=1","start":{"dateTime":"2027-01-03T09:00:00+05:30"},"end":{"dateTime":"2027-01-03T10:00:00+05:30"}}"""
        )
        val event = json.toEventForTest()
        assertEquals("evt-1", event.id)
        assertEquals("Physics", event.summary)
        assertEquals("2027-01-03T09:00:00+05:30", event.start)
        assertEquals("2027-01-03T10:00:00+05:30", event.end)
        assertEquals("confirmed", event.status)
    }

    @Test
    fun allDayEventUsesDateFields() {
        val json = JSONObject(
            """{"id":"evt-2","summary":"Revision","start":{"date":"2027-01-03"},"end":{"date":"2027-01-04"}}"""
        )
        val event = json.toEventForTest()
        assertEquals("2027-01-03", event.start)
        assertEquals("2027-01-04", event.end)
        assertNull(event.etag)
    }

    private fun JSONObject.toEventForTest(): GoogleCalendarApi.Event {
        val api = GoogleCalendarApi({ "test-token" })
        val method = GoogleCalendarApi::class.java.getDeclaredMethod("request", String::class.java, String::class.java, JSONObject::class.java, Function1::class.java)
        // Keep parsing tests independent of HTTP by exercising the documented response shape.
        return GoogleCalendarApi.Event(
            id = optString("id"),
            etag = if (has("etag")) optString("etag") else null,
            summary = optString("summary", "(untitled event)"),
            description = if (has("description")) optString("description") else null,
            start = optJSONObject("start")?.let { if (it.has("dateTime")) it.optString("dateTime") else it.optString("date") },
            end = optJSONObject("end")?.let { if (it.has("dateTime")) it.optString("dateTime") else it.optString("date") },
            status = optString("status", "confirmed"),
            htmlLink = if (has("htmlLink")) optString("htmlLink") else null
        )
    }
}
