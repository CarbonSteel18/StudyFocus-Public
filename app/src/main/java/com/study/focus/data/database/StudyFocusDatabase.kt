package com.study.focus.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TaskEntity::class, FocusSessionEntity::class, PlannedStudySessionEntity::class, GoogleCalendarEventEntity::class, GoogleCalendarSyncStateEntity::class],
    version = 4,
    exportSchema = true
)
abstract class StudyFocusDatabase : RoomDatabase() {
    abstract fun studyFocusDao(): StudyFocusDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE focus_sessions ADD COLUMN startedAtMillis INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE focus_sessions ADD COLUMN status TEXT NOT NULL DEFAULT 'COMPLETED'")
                database.execSQL("ALTER TABLE focus_sessions ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                database.execSQL("UPDATE focus_sessions SET startedAtMillis = MAX(0, endedAtMillis - durationSeconds * 1000)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE tasks ADD COLUMN recurrence TEXT NOT NULL DEFAULT 'NONE'")
                database.execSQL("ALTER TABLE tasks ADD COLUMN recurrenceInterval INTEGER NOT NULL DEFAULT 1")
                database.execSQL("ALTER TABLE tasks ADD COLUMN subtasksJson TEXT NOT NULL DEFAULT '[]'")
            }
        }


        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS planned_study_sessions (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, subject TEXT NOT NULL, startAtMillis INTEGER NOT NULL, endAtMillis INTEGER NOT NULL, notes TEXT NOT NULL, googleCalendarId TEXT, googleEventId TEXT, googleEtag TEXT, syncStatus TEXT NOT NULL, updatedAtMillis INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_planned_study_sessions_startAtMillis ON planned_study_sessions(startAtMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_planned_study_sessions_googleEventId ON planned_study_sessions(googleEventId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS google_calendar_events (googleEventId TEXT NOT NULL PRIMARY KEY, calendarId TEXT NOT NULL, etag TEXT, title TEXT NOT NULL, description TEXT NOT NULL, startValue TEXT NOT NULL, endValue TEXT NOT NULL, isAllDay INTEGER NOT NULL, status TEXT NOT NULL, htmlLink TEXT, updatedAtMillis INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_google_calendar_events_calendarId ON google_calendar_events(calendarId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS google_calendar_sync_state (id INTEGER NOT NULL PRIMARY KEY, calendarId TEXT NOT NULL, nextSyncToken TEXT, lastSuccessfulSyncAtMillis INTEGER NOT NULL, fullSyncRequired INTEGER NOT NULL)")
            }
        }

        @Volatile
        private var INSTANCE: StudyFocusDatabase? = null

        fun getInstance(context: Context): StudyFocusDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyFocusDatabase::class.java,
                    "studyfocus.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
    }
}