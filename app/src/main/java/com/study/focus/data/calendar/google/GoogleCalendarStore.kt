package com.study.focus.data.calendar.google

import com.study.focus.data.database.GoogleCalendarEventEntity
import com.study.focus.data.database.GoogleCalendarSyncStateEntity
import com.study.focus.data.database.PlannedStudySessionEntity
import com.study.focus.data.database.StudyFocusDao

/**
 * Local persistence boundary for calendar sync. Imported Google events and
 * StudyFocus-owned planned sessions are deliberately stored separately.
 */
class GoogleCalendarStore(private val dao: StudyFocusDao) : GoogleCalendarSyncStore {
    override suspend fun plannedSessions(): List<PlannedStudySessionEntity> =
        dao.getPlannedStudySessions()

    override suspend fun savePlannedSession(session: PlannedStudySessionEntity) {
        require(session.title.isNotBlank()) { "Planned session title cannot be empty." }
        require(session.startAtMillis >= 0L && session.endAtMillis > session.startAtMillis) {
            "Planned session time range is invalid."
        }
        dao.putPlannedStudySession(session)
    }

    suspend fun removePlannedSession(id: String) {
        dao.deletePlannedStudySession(id)
        // Deliberately do not delete the linked Google event.
    }

    suspend fun importedEvents(calendarId: String): List<GoogleCalendarEventEntity> =
        dao.getGoogleCalendarEvents(calendarId)

    suspend fun replaceImportedEvents(events: List<GoogleCalendarEventEntity>) {
        dao.putGoogleCalendarEvents(events)
    }

    override suspend fun syncState(): GoogleCalendarSyncStateEntity? =
        dao.getGoogleCalendarSyncState()

    override suspend fun saveSyncState(state: GoogleCalendarSyncStateEntity) {
        require(state.id == 1) { "Only the primary sync-state record is supported." }
        dao.putGoogleCalendarSyncState(state)
    }

    override suspend fun applyImportedSync(
        calendarId: String,
        events: List<GoogleCalendarEventEntity>,
        deletedEventIds: List<String>,
        state: GoogleCalendarSyncStateEntity,
        replaceExisting: Boolean
    ) {
        require(state.id == 1) { "Only the primary sync-state record is supported." }
        require(state.calendarId == calendarId) { "Sync state calendar does not match the request." }
        dao.applyGoogleCalendarSync(
            calendarId = calendarId,
            events = events,
            deletedEventIds = deletedEventIds,
            state = state,
            replaceExisting = replaceExisting
        )
    }
}
