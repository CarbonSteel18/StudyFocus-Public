package com.study.focus.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TaskEntity::class, FocusSessionEntity::class],
    version = 2,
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

        @Volatile
        private var INSTANCE: StudyFocusDatabase? = null

        fun getInstance(context: Context): StudyFocusDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyFocusDatabase::class.java,
                    "studyfocus.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}