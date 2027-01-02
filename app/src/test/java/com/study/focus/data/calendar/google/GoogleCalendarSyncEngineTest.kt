package com.study.focus.data.calendar.google

import com.study.focus.data.database.GoogleCalendarEventEntity
import com.study.focus.data.database.GoogleCalendarSyncStateEntity
import com.study.focus.data.database.PlannedStudySessionEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleCalendarSyncEngineTest {
    @Test
    fun fullSyncFollowsEveryPageAndStoresFinalSyncToken() = runBlocking {
        val api = FakeApi(
            pages = mutableMapOf(
                null to page(event("event-1"), nextPage = "page-2"),
                "page-2" to page(event("event-2"), nextSync = "sync-1")
            )
        )
        val store = FakeStore()
        val result = GoogleCalendarSyncEngine(api, store) { 1234L }.synchronize()

        assertTrue(result.fullSync)
        assertEquals(2, result.importedCount)
        assertEquals(listOf("event-1", "event-2"), store.events.map { it.googleEventId })
        assertEquals("sync-1", store.state?.nextSyncToken)
        assertFalse(store.state!!.fullSyncRequired)
        assertTrue(store.lastReplaceExisting)
    }

    @Test
    fun incrementalSyncUsesSavedTokenAndAppliesCancellations() = runBlocking {
        val store = FakeStore().apply {
            state = GoogleCalendarSyncStateEntity(
                calendarId = "primary",
                nextSyncToken = "sync-old",
                fullSyncRequired = false
            )
        }
        val api = FakeApi(
            pages = mutableMapOf(
                null to page(event("event-2"), event("event-1", status = "cancelled"), nextSync = "sync-new")
            )
        )

        val result = GoogleCalendarSyncEngine(api, store) { 5678L }.synchronize()

        assertFalse(result.fullSync)
        assertEquals("sync-old", api.receivedSyncTokens.single())
        assertEquals(1, result.importedCount)
        assertEquals(listOf("event-2"), store.events.map { it.googleEventId })
        assertEquals(listOf("event-1"), store.deletedIds)
        assertEquals("sync-new", store.state?.nextSyncToken)
        assertFalse(store.lastReplaceExisting)
    }

    @Test
    fun expiredSyncTokenFallsBackToFullSync() = runBlocking {
        val store = FakeStore().apply {
            state = GoogleCalendarSyncStateEntity(
                calendarId = "primary",
                nextSyncToken = "expired",
                fullSyncRequired = false
            )
        }
        val api = FakeApi(
            pages = mutableMapOf(null to page(event("fresh"), nextSync = "fresh-token")),
            failIncrementalOnce = true
        )

        val result = GoogleCalendarSyncEngine(api, store).synchronize()

        assertTrue(result.fullSync)
        assertEquals(1, result.importedCount)
        assertEquals("fresh-token", store.state?.nextSyncToken)
        assertTrue(store.lastReplaceExisting)
    }

    @Test
    fun plannedSessionInsertUsesStableIdAndSavesLink() = runBlocking {
        val session = PlannedStudySessionEntity(
            id = "session-123",
            title = "Physics revision",
            subject = "Physics",
            startAtMillis = 1_700_000_000_000L,
            endAtMillis = 1_700_003_600_000L,
            updatedAtMillis = 1L
        )
        val store = FakeStore().apply { sessions += session }
        val api = FakeApi()

        val result = GoogleCalendarSyncEngine(api, store).synchronizePlannedSessions()

        assertEquals(1, result.plannedSessionsCreated)
        assertTrue(api.createdDraft!!.id!!.startsWith("sf"))
        assertEquals(api.createdEvent.id, store.sessions.single().googleEventId)
        assertEquals("SYNCED", store.sessions.single().syncStatus)
    }

    private class FakeApi(
        private val pages: MutableMap<String?, GoogleCalendarApi.EventPage> = mutableMapOf(),
        private var failIncrementalOnce: Boolean = false
    ) : GoogleCalendarEventsClient {
        val receivedSyncTokens = mutableListOf<String?>()
        var createdDraft: GoogleCalendarApi.EventDraft? = null
        val createdEvent = event("created-event")

        override suspend fun listEvents(
            calendarId: String,
            timeMin: String?,
            timeMax: String?,
            pageToken: String?,
            syncToken: String?
        ): GoogleCalendarApi.EventPage {
            receivedSyncTokens += syncToken
            if (syncToken != null && failIncrementalOnce) {
                failIncrementalOnce = false
                throw GoogleCalendarApiException(410, "Sync token expired")
            }
            return pages[pageToken] ?: page()
        }

        override suspend fun createEvent(
            calendarId: String,
            draft: GoogleCalendarApi.EventDraft
        ): GoogleCalendarApi.Event {
            createdDraft = draft
            return createdEvent
        }

        override suspend fun getEvent(calendarId: String, eventId: String) = createdEvent

        override suspend fun updateEvent(
            calendarId: String,
            eventId: String,
            draft: GoogleCalendarApi.EventDraft,
            expectedEtag: String?
        ) = createdEvent
    }

    private class FakeStore : GoogleCalendarSyncStore {
        var state: GoogleCalendarSyncStateEntity? = null
        val events = mutableListOf<GoogleCalendarEventEntity>()
        val deletedIds = mutableListOf<String>()
        val sessions = mutableListOf<PlannedStudySessionEntity>()
        var lastReplaceExisting = false

        override suspend fun syncState() = state
        override suspend fun saveSyncState(state: GoogleCalendarSyncStateEntity) { this.state = state }

        override suspend fun applyImportedSync(
            calendarId: String,
            events: List<GoogleCalendarEventEntity>,
            deletedEventIds: List<String>,
            state: GoogleCalendarSyncStateEntity,
            replaceExisting: Boolean
        ) {
            if (replaceExisting) this.events.clear()
            this.events.removeAll { it.googleEventId in deletedEventIds }
            this.events.removeAll { old -> events.any { it.googleEventId == old.googleEventId } }
            this.events += events
            deletedIds += deletedEventIds
            this.state = state
            lastReplaceExisting = replaceExisting
        }

        override suspend fun plannedSessions() = sessions.toList()
        override suspend fun savePlannedSession(session: PlannedStudySessionEntity) {
            val index = sessions.indexOfFirst { it.id == session.id }
            if (index >= 0) sessions[index] = session else sessions += session
        }
    }

    private companion object {
        fun event(id: String, status: String = "confirmed") = GoogleCalendarApi.Event(
            id = id,
            etag = "etag-$id",
            summary = "Event $id",
            description = null,
            start = "2027-01-02T10:00:00Z",
            end = "2027-01-02T11:00:00Z",
            status = status,
            htmlLink = null
        )

        fun page(
            vararg events: GoogleCalendarApi.Event,
            nextPage: String? = null,
            nextSync: String? = null
        ) = GoogleCalendarApi.EventPage(events.toList(), nextPage, nextSync)
    }
}
