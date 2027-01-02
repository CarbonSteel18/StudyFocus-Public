package com.study.focus.data.calendar.google

import com.study.focus.data.database.GoogleCalendarEventEntity
import com.study.focus.data.database.GoogleCalendarSyncStateEntity
import com.study.focus.data.database.PlannedStudySessionEntity
import java.security.MessageDigest
import java.time.Instant

/**
 * Narrow API boundary so synchronization can be tested without network access.
 */
internal interface GoogleCalendarEventsClient {
    suspend fun listEvents(
        calendarId: String,
        timeMin: String? = null,
        timeMax: String? = null,
        pageToken: String? = null,
        syncToken: String? = null
    ): GoogleCalendarApi.EventPage

    suspend fun createEvent(
        calendarId: String,
        draft: GoogleCalendarApi.EventDraft
    ): GoogleCalendarApi.Event

    suspend fun getEvent(calendarId: String, eventId: String): GoogleCalendarApi.Event

    suspend fun updateEvent(
        calendarId: String,
        eventId: String,
        draft: GoogleCalendarApi.EventDraft,
        expectedEtag: String?
    ): GoogleCalendarApi.Event
}

internal interface GoogleCalendarSyncStore {
    suspend fun syncState(): GoogleCalendarSyncStateEntity?
    suspend fun saveSyncState(state: GoogleCalendarSyncStateEntity)
    suspend fun applyImportedSync(
        calendarId: String,
        events: List<GoogleCalendarEventEntity>,
        deletedEventIds: List<String>,
        state: GoogleCalendarSyncStateEntity,
        replaceExisting: Boolean
    )
    suspend fun plannedSessions(): List<PlannedStudySessionEntity>
    suspend fun savePlannedSession(session: PlannedStudySessionEntity)
}

data class GoogleCalendarSyncResult(
    val fullSync: Boolean,
    val importedCount: Int,
    val deletedCount: Int,
    val plannedSessionsCreated: Int = 0,
    val plannedSessionsUpdated: Int = 0,
    val conflicts: Int = 0
)

/**
 * Performs complete and incremental imports, and publishes only StudyFocus-owned
 * planned sessions. Imported calendar events are never modified.
 */
internal class GoogleCalendarSyncEngine(
    private val api: GoogleCalendarEventsClient,
    private val store: GoogleCalendarSyncStore,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend fun synchronize(calendarId: String = "primary"): GoogleCalendarSyncResult {
        require(calendarId.isNotBlank()) { "Calendar ID cannot be blank." }
        val saved = store.syncState()
        if (saved == null || saved.calendarId != calendarId ||
            saved.fullSyncRequired || saved.nextSyncToken.isNullOrBlank()
        ) {
            return fullSync(calendarId)
        }

        return try {
            incrementalSync(calendarId, saved)
        } catch (error: GoogleCalendarApiException) {
            if (error.httpStatus != 410) throw error
            store.saveSyncState(
                saved.copy(nextSyncToken = null, fullSyncRequired = true)
            )
            fullSync(calendarId)
        }
    }

    /**
     * Publishes local planned sessions. Stable client-generated event IDs make
     * retries idempotent if the server accepted an insert but the app lost its
     * response before saving the Google event ID locally.
     */
    suspend fun synchronizePlannedSessions(calendarId: String = "primary"): GoogleCalendarSyncResult {
        require(calendarId.isNotBlank()) { "Calendar ID cannot be blank." }
        var created = 0
        var updated = 0
        var conflicts = 0

        for (session in store.plannedSessions()) {
            val draft = GoogleCalendarApi.EventDraft(
                id = stableGoogleEventId(session.id),
                summary = session.title,
                description = buildString {
                    if (session.subject.isNotBlank()) append("Subject: ").append(session.subject)
                    if (session.notes.isNotBlank()) {
                        if (isNotEmpty()) append("\n\n")
                        append(session.notes)
                    }
                }.ifBlank { null },
                startDateTime = Instant.ofEpochMilli(session.startAtMillis).toString(),
                endDateTime = Instant.ofEpochMilli(session.endAtMillis).toString()
            )

            if (session.googleEventId.isNullOrBlank()) {
                val event = try {
                    api.createEvent(calendarId, draft)
                } catch (error: GoogleCalendarApiException) {
                    if (error.httpStatus != 409) throw error
                    api.getEvent(calendarId, draft.id!!)
                }
                store.savePlannedSession(
                    session.copy(
                        googleCalendarId = calendarId,
                        googleEventId = event.id,
                        googleEtag = event.etag,
                        syncStatus = "SYNCED",
                        updatedAtMillis = clock()
                    )
                )
                created++
            } else {
                try {
                    val event = api.updateEvent(
                        calendarId,
                        session.googleEventId,
                        draft.copy(id = null),
                        session.googleEtag
                    )
                    store.savePlannedSession(
                        session.copy(
                            googleCalendarId = calendarId,
                            googleEtag = event.etag,
                            syncStatus = "SYNCED",
                            updatedAtMillis = clock()
                        )
                    )
                    updated++
                } catch (error: GoogleCalendarApiException) {
                    if (error.httpStatus == 412) {
                        store.savePlannedSession(session.copy(syncStatus = "CONFLICT"))
                        conflicts++
                    } else {
                        throw error
                    }
                }
            }
        }

        return GoogleCalendarSyncResult(
            fullSync = false,
            importedCount = 0,
            deletedCount = 0,
            plannedSessionsCreated = created,
            plannedSessionsUpdated = updated,
            conflicts = conflicts
        )
    }

    private suspend fun fullSync(calendarId: String): GoogleCalendarSyncResult {
        val events = mutableListOf<GoogleCalendarEventEntity>()
        val deleted = mutableListOf<String>()
        var pageToken: String? = null
        var nextSyncToken: String? = null

        do {
            val page = api.listEvents(calendarId = calendarId, pageToken = pageToken)
            page.items.forEach { event ->
                if (event.status == "cancelled") deleted += event.id
                else event.toEntity(calendarId, clock())?.let(events::add)
            }
            pageToken = page.nextPageToken
            if (pageToken == null) nextSyncToken = page.nextSyncToken
        } while (pageToken != null)

        val state = GoogleCalendarSyncStateEntity(
            calendarId = calendarId,
            nextSyncToken = nextSyncToken,
            lastSuccessfulSyncAtMillis = clock(),
            fullSyncRequired = nextSyncToken.isNullOrBlank()
        )
        store.applyImportedSync(calendarId, events, deleted, state, replaceExisting = true)
        return GoogleCalendarSyncResult(true, events.size, deleted.size)
    }

    private suspend fun incrementalSync(
        calendarId: String,
        saved: GoogleCalendarSyncStateEntity
    ): GoogleCalendarSyncResult {
        val events = mutableListOf<GoogleCalendarEventEntity>()
        val deleted = mutableListOf<String>()
        var pageToken: String? = null
        var nextSyncToken: String? = null

        do {
            val page = api.listEvents(
                calendarId = calendarId,
                pageToken = pageToken,
                syncToken = saved.nextSyncToken
            )
            page.items.forEach { event ->
                if (event.status == "cancelled") deleted += event.id
                else event.toEntity(calendarId, clock())?.let(events::add)
            }
            pageToken = page.nextPageToken
            if (pageToken == null) nextSyncToken = page.nextSyncToken
        } while (pageToken != null)

        val state = saved.copy(
            nextSyncToken = nextSyncToken,
            lastSuccessfulSyncAtMillis = clock(),
            fullSyncRequired = nextSyncToken.isNullOrBlank()
        )
        store.applyImportedSync(calendarId, events, deleted, state, replaceExisting = false)
        return GoogleCalendarSyncResult(false, events.size, deleted.size)
    }

    private fun GoogleCalendarApi.Event.toEntity(
        calendarId: String,
        updatedAtMillis: Long
    ): GoogleCalendarEventEntity? {
        val eventStart = start ?: return null
        val eventEnd = end ?: return null
        return GoogleCalendarEventEntity(
            googleEventId = id,
            calendarId = calendarId,
            etag = etag,
            title = summary,
            description = description.orEmpty(),
            startValue = eventStart,
            endValue = eventEnd,
            isAllDay = !eventStart.contains('T'),
            status = status,
            htmlLink = htmlLink,
            updatedAtMillis = updatedAtMillis
        )
    }

    private fun stableGoogleEventId(sessionId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sessionId.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        // Google event IDs accept lowercase base32hex characters; hexadecimal is a subset.
        return "sf$hex"
    }
}
