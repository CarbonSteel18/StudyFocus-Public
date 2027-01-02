package com.study.focus.data.calendar.google

import com.study.focus.data.database.GoogleCalendarEventEntity
import com.study.focus.data.database.GoogleCalendarSyncStateEntity
import com.study.focus.data.database.PlannedStudySessionEntity
import com.study.focus.data.database.StudyFocusDao

/**
 * Local persistence boundary for calendar sync. Imported Google events and
 * StudyFocus-owned planned sessions are deliberately stored separately.
 */
class GoogleCalendarStore(private val dao: StudyFocusDao) {
    suspend fun plannedSessions(): List<PlannedStudySessionEntity> = dao.getPlannedStudySessions()

    suspend fun savePlannedSession(session: PlannedStudySessionEntity) {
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

    suspend fun syncState(): GoogleCalendarSyncStateEntity? = dao.getGoogleCalendarSyncState()

    suspend fun saveSyncState(state: GoogleCalendarSyncStateEntity) {
        require(state.id == 1) { "Only the primary sync-state record is supported." }
        dao.putGoogleCalendarSyncState(state)
    }
}
