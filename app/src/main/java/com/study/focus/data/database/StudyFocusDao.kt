package com.study.focus.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface StudyFocusDao {
    @Query("SELECT * FROM tasks ORDER BY CASE WHEN dueAtMillis = 0 THEN 1 ELSE 0 END, dueAtMillis ASC, id ASC")
    suspend fun getTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    @Transaction
    suspend fun replaceTasks(tasks: List<TaskEntity>) {
        clearTasks()
        putTasks(tasks)
    }

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("UPDATE tasks SET isDone = :done WHERE id = :id")
    suspend fun setTaskDone(id: Long, done: Boolean)

    @Query("SELECT * FROM focus_sessions ORDER BY endedAtMillis DESC")
    suspend fun getSessions(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSessions(sessions: List<FocusSessionEntity>)

    @Query("UPDATE focus_sessions SET notes = :notes WHERE id = :id")
    suspend fun updateSessionNotes(id: String, notes: String)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearSessions()

    @Transaction
    suspend fun replaceAllData(tasks: List<TaskEntity>, sessions: List<FocusSessionEntity>) {
        clearTasks()
        putTasks(tasks)
        clearSessions()
        insertSessions(sessions)
        pruneSessions()
    }

    @Query("DELETE FROM focus_sessions WHERE id NOT IN (SELECT id FROM focus_sessions ORDER BY endedAtMillis DESC LIMIT 500)")
    suspend fun pruneSessions()


    @Query("SELECT * FROM planned_study_sessions ORDER BY startAtMillis ASC")
    suspend fun getPlannedStudySessions(): List<PlannedStudySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putPlannedStudySession(session: PlannedStudySessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putPlannedStudySessions(sessions: List<PlannedStudySessionEntity>)

    @Query("DELETE FROM planned_study_sessions WHERE id = :id")
    suspend fun deletePlannedStudySession(id: String)

    @Query("SELECT * FROM google_calendar_events WHERE calendarId = :calendarId ORDER BY startValue ASC")
    suspend fun getGoogleCalendarEvents(calendarId: String): List<GoogleCalendarEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putGoogleCalendarEvents(events: List<GoogleCalendarEventEntity>)

    @Query("DELETE FROM google_calendar_events WHERE calendarId = :calendarId")
    suspend fun clearGoogleCalendarEvents(calendarId: String)

    @Query("DELETE FROM google_calendar_events WHERE calendarId = :calendarId AND googleEventId IN (:eventIds)")
    suspend fun deleteGoogleCalendarEvents(calendarId: String, eventIds: List<String>)

    @Transaction
    suspend fun applyGoogleCalendarSync(
        calendarId: String,
        events: List<GoogleCalendarEventEntity>,
        deletedEventIds: List<String>,
        state: GoogleCalendarSyncStateEntity,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) clearGoogleCalendarEvents(calendarId)
        if (deletedEventIds.isNotEmpty()) deleteGoogleCalendarEvents(calendarId, deletedEventIds)
        if (events.isNotEmpty()) putGoogleCalendarEvents(events)
        putGoogleCalendarSyncState(state)
    }

    @Query("SELECT * FROM google_calendar_sync_state WHERE id = 1 LIMIT 1")
    suspend fun getGoogleCalendarSyncState(): GoogleCalendarSyncStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putGoogleCalendarSyncState(state: GoogleCalendarSyncStateEntity)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun taskCount(): Int

    @Query("SELECT COUNT(*) FROM focus_sessions")
    suspend fun sessionCount(): Int
}
