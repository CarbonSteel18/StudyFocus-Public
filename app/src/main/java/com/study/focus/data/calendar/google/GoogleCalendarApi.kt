package com.study.focus.data.calendar.google

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Minimal Calendar v3 REST client. The caller owns authorization and token refresh. */
class GoogleCalendarApi(
    private val accessTokenProvider: suspend () -> String,
    private val baseUrl: String = "https://www.googleapis.com/calendar/v3"
) : GoogleCalendarEventsClient {
    data class Event(
        val id: String,
        val etag: String?,
        val summary: String,
        val description: String?,
        val start: String?,
        val end: String?,
        val status: String,
        val htmlLink: String?
    )

    data class EventPage(
        val items: List<Event>,
        val nextPageToken: String?,
        val nextSyncToken: String?
    )

    data class EventDraft(
        val summary: String,
        val description: String? = null,
        val startDateTime: String,
        val endDateTime: String,
        val timeZone: String? = null,
        /** Optional caller-supplied ID, used for idempotent StudyFocus inserts. */
        val id: String? = null
    )

    internal fun parseEvent(json: JSONObject): Event = json.toEvent()

    override suspend fun listEvents(
        calendarId: String,
        timeMin: String?,
        timeMax: String?,
        pageToken: String?,
        syncToken: String?
    ): EventPage {
        require(syncToken == null || (timeMin == null && timeMax == null)) {
            "Time bounds cannot be combined with an incremental sync token."
        }
        return request("GET", eventCollectionUrl(calendarId, buildList {
            add("singleEvents=true")
            add("showDeleted=true")
            timeMin?.let { add("timeMin=${encode(it)}") }
            timeMax?.let { add("timeMax=${encode(it)}") }
            pageToken?.let { add("pageToken=${encode(it)}") }
            syncToken?.let { add("syncToken=${encode(it)}") }
        }.joinToString("&"))) { json ->
            EventPage(
                items = json.optJSONArray("items").toEventList(),
                nextPageToken = json.optStringOrNull("nextPageToken"),
                nextSyncToken = json.optStringOrNull("nextSyncToken")
            )
        }
    }

    override suspend fun createEvent(calendarId: String, draft: EventDraft): Event {
        require(draft.summary.isNotBlank()) { "Event title cannot be empty." }
        require(draft.startDateTime.isNotBlank() && draft.endDateTime.isNotBlank()) {
            "Event start and end are required."
        }
        return request("POST", eventCollectionUrl(calendarId), draft.toJson()) { it.toEvent() }
    }

    override suspend fun getEvent(calendarId: String, eventId: String): Event {
        require(eventId.isNotBlank()) { "Google Calendar event ID cannot be empty." }
        return request(
            "GET",
            "${eventCollectionUrl(calendarId)}/${encodePath(eventId)}"
        ) { it.toEvent() }
    }

    override suspend fun updateEvent(
        calendarId: String,
        eventId: String,
        draft: EventDraft,
        expectedEtag: String?
    ): Event {
        require(eventId.isNotBlank()) { "Google Calendar event ID cannot be empty." }
        require(draft.summary.isNotBlank()) { "Event title cannot be empty." }
        return request(
            "PATCH",
            "${eventCollectionUrl(calendarId)}/${encodePath(eventId)}",
            draft.toJson(),
            expectedEtag
        ) { it.toEvent() }
    }

    private suspend fun <T> request(
        method: String,
        endpoint: String,
        body: JSONObject? = null,
        ifMatch: String? = null,
        parse: (JSONObject) -> T
    ): T = withContext(Dispatchers.IO) {
        val token = accessTokenProvider().trim()
        require(token.isNotEmpty()) { "Google Calendar authorization is not available." }
        val connection = (URL("${baseUrl.trimEnd('/')}/$endpoint").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/json")
            if (!ifMatch.isNullOrBlank()) connection.setRequestProperty("If-Match", ifMatch)
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val message = runCatching { JSONObject(text).optJSONObject("error")?.optString("message") }
                    .getOrNull().orEmpty().ifBlank { "Google Calendar request failed (HTTP $status)." }
                throw GoogleCalendarApiException(status, message)
            }
            parse(JSONObject(text))
        } finally {
            connection.disconnect()
        }
    }

    private fun EventDraft.toJson(): JSONObject {
        fun endpoint(value: String): JSONObject = JSONObject().put("dateTime", value).apply {
            timeZone?.let { put("timeZone", it) }
        }
        return JSONObject()
            .put("summary", summary.trim())
            .put("start", endpoint(startDateTime))
            .put("end", endpoint(endDateTime))
            .apply {
                id?.let { put("id", it) }
                description?.let { put("description", it) }
            }
    }

    private fun eventCollectionUrl(calendarId: String, query: String? = null): String =
        "calendars/${encodePath(calendarId)}/events" + if (query.isNullOrBlank()) "" else "?$query"

    private fun JSONArray?.toEventList(): List<Event> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val item = optJSONObject(index) ?: continue
                if (item.optString("id").isNotBlank()) add(item.toEvent())
            }
        }
    }

    private fun JSONObject.toEvent() = Event(
        id = optString("id"),
        etag = optStringOrNull("etag"),
        summary = optString("summary", "(untitled event)"),
        description = optStringOrNull("description"),
        start = optJSONObject("start")?.let { it.optStringOrNull("dateTime") ?: it.optStringOrNull("date") },
        end = optJSONObject("end")?.let { it.optStringOrNull("dateTime") ?: it.optStringOrNull("date") },
        status = optString("status", "confirmed"),
        htmlLink = optStringOrNull("htmlLink")
    )

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
    private fun encodePath(value: String): String = encode(value).replace("+", "%20")
}

class GoogleCalendarApiException(
    val httpStatus: Int,
    message: String
) : Exception(message)
