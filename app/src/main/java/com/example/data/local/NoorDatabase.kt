package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SurahBookmarkEntity::class,
        AyahBookmarkEntity::class,
        DuaBookmarkEntity::class,
        TasbeehSessionEntity::class,
        KidsCompletedItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun noorDao(): NoorDao

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `kids_completed_items` (" +
                        "`itemId` TEXT NOT NULL, " +
                        "`category` TEXT NOT NULL, " +
                        "`starsEarned` INTEGER NOT NULL, " +
                        "`timestamp` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`itemId`))"
                )
            }
        }

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_e_huda.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    // Zero data loss policy: never use destructive migration fallbacks.
                    // Always add explicit non-destructive Migration(old, new) objects when incrementing DB version.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
