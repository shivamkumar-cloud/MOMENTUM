
package com.example.momentum.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.momentum.data.local.dao.RecurringTaskDao
import com.example.momentum.data.local.dao.TaskDao
import com.example.momentum.data.local.entity.RecurringTaskEntity
import com.example.momentum.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        RecurringTaskEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MomentumDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    abstract fun recurringTaskDao(): RecurringTaskDao

    companion object {

        @Volatile
        private var INSTANCE: MomentumDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN priority TEXT NOT NULL DEFAULT 'Medium'"
                )
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN dueDate INTEGER"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN recurringTaskId INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN scheduledDate TEXT"
                )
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

                // Keep the lowest-ID occurrence for each recurring
                // task and scheduled date.
                // Remove only duplicate recurring occurrences.
                db.execSQL(
                    """
                    DELETE FROM tasks
                    WHERE recurringTaskId IS NOT NULL
                      AND scheduledDate IS NOT NULL
                      AND id NOT IN (
                          SELECT MIN(id)
                          FROM tasks
                          WHERE recurringTaskId IS NOT NULL
                            AND scheduledDate IS NOT NULL
                          GROUP BY recurringTaskId, scheduledDate
                      )
                    """.trimIndent()
                )

                // Prevent duplicate occurrences in the future.
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    index_tasks_recurringTaskId_scheduledDate
                    ON tasks (recurringTaskId, scheduledDate)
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
                        MIGRATION_4_5
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
