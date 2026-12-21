package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [OmrAttemptEntity::class, ActiveSessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class OmrDatabase : RoomDatabase() {
    abstract fun omrDao(): OmrDao

    companion object {
        @Volatile
        private var INSTANCE: OmrDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN examCategory TEXT NOT NULL DEFAULT 'OTHER'")
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN extraTenMinutesForE INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN fifthOptionRuleEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN blankPenaltyEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN markedECount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN blankCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE omr_attempts ADD COLUMN blankPenaltyLost REAL NOT NULL DEFAULT 0.0")

                db.execSQL("ALTER TABLE active_session ADD COLUMN examCategory TEXT NOT NULL DEFAULT 'OTHER'")
                db.execSQL("ALTER TABLE active_session ADD COLUMN extraTenMinutesForE INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE active_session ADD COLUMN fifthOptionRuleEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE active_session ADD COLUMN blankPenaltyEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): OmrDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OmrDatabase::class.java,
                    "omr_sheet_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
