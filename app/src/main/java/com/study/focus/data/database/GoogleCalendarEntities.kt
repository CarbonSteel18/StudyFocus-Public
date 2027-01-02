package com.study.focus.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A StudyFocus-owned planned session. A Google event is editable only when
 * googleEventId is explicitly linked to this record.
 */
@Entity(
    tableName = "planned_study_sessions",
    indices = [Index(value = ["startAtMillis"]), Index(value = ["googleEventId"])]
)
data class PlannedStudySessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String = "General",
    val startAtMillis: Long,
    val endAtMillis: Long,
    val notes: String = "",
    val googleCalendarId: String? = null,
    val googleEventId: String? = null,
    val googleEtag: String? = null,
    val syncStatus: String = "LOCAL_ONLY",
    val updatedAtMillis: Long
)

@Entity(
    tableName = "google_calendar_events",
    indices = [Index(value = ["calendarId"])]
)
data class GoogleCalendarEventEntity(
    @PrimaryKey val googleEventId: String,
    val calendarId: String,
    val etag: String? = null,
    val title: String,
    val description: String = "",
    /** RFC3339 dateTime or YYYY-MM-DD date value from Google Calendar. */
    val startValue: String,
    val endValue: String,
    val isAllDay: Boolean,
    val status: String = "confirmed",
    val htmlLink: String? = null,
    val updatedAtMillis: Long
)

@Entity(tableName = "google_calendar_sync_state")
data class GoogleCalendarSyncStateEntity(
    @PrimaryKey val id: Int = 1,
    val calendarId: String = "primary",
    val nextSyncToken: String? = null,
    val lastSuccessfulSyncAtMillis: Long = 0L,
    val fullSyncRequired: Boolean = true
)
