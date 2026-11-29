package com.example.momentum.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.momentum.data.local.dao.CompletionDao
import com.example.momentum.data.local.dao.FocusSessionDao
import com.example.momentum.data.local.dao.HabitDao
import com.example.momentum.data.local.dao.RecurringTaskDao
import com.example.momentum.data.local.dao.TaskDao
import com.example.momentum.data.local.entity.CompletionEntity
import com.example.momentum.data.local.entity.FocusSessionEntity
import com.example.momentum.data.local.entity.HabitEntity
import com.example.momentum.data.local.entity.RecurringTaskEntity
import com.example.momentum.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        RecurringTaskEntity::class,
        HabitEntity::class,
        FocusSessionEntity::class,
        CompletionEntity::class
    ],
    version = 7,
    exportSchema = true
)
abstract class MomentumDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun recurringTaskDao(): RecurringTaskDao
    abstract fun habitDao(): HabitDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun completionDao(): CompletionDao

    companion object {

        @Volatile
        private var INSTANCE: MomentumDatabase? = null

        // ── Migrations ────────────────────────────────────────────────────────

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN priority TEXT NOT NULL DEFAULT 'Medium'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN dueDate INTEGER")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN recurringTaskId INTEGER")
                db.execSQL("ALTER TABLE tasks ADD COLUMN scheduledDate TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurring_tasks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        priority TEXT NOT NULL DEFAULT 'Medium',
                        repeatType TEXT NOT NULL DEFAULT 'Daily',
                        dueTime TEXT,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    DELETE FROM tasks
                    WHERE recurringTaskId IS NOT NULL
                      AND scheduledDate IS NOT NULL
                      AND id NOT IN (
                          SELECT MIN(id) FROM tasks
                          WHERE recurringTaskId IS NOT NULL
                            AND scheduledDate IS NOT NULL
                          GROUP BY recurringTaskId, scheduledDate
                      )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    index_tasks_recurringTaskId_scheduledDate
                    ON tasks (recurringTaskId, scheduledDate)
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN completedAt INTEGER")
            }
        }

        /** v7: Adds Habits, Focus Sessions, and Completions tables. */
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habits (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL DEFAULT '',
                        frequency TEXT NOT NULL DEFAULT 'Daily',
                        currentStreak INTEGER NOT NULL DEFAULT 0,
                        bestStreak INTEGER NOT NULL DEFAULT 0,
                        lastCompletedDate TEXT,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS focus_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        taskId INTEGER,
                        startedAt INTEGER NOT NULL,
                        completedAt INTEGER,
                        plannedMinutes INTEGER NOT NULL,
                        actualMinutes INTEGER NOT NULL DEFAULT 0,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        sessionDate TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS completions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        taskId INTEGER,
                        habitId INTEGER,
                        completedAt INTEGER NOT NULL,
                        durationMinutes INTEGER,
                        dateString TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): MomentumDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MomentumDatabase::class.java,
                    "momentum_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
