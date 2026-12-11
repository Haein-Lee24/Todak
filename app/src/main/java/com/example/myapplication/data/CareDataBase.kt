package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE care_records " +
                    "ADD COLUMN petId TEXT NOT NULL DEFAULT 'default_pet'"
        )
    }
}

@Database(
    entities = [SavedCareRecord::class],
    version = 2,
    exportSchema = false
)
abstract class CareDatabase : RoomDatabase() {

    abstract fun savedCareRecordDao(): SavedCareRecordDao

    companion object {
        @Volatile
        private var instance: CareDatabase? = null

        fun getDatabase(context: Context): CareDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CareDatabase::class.java,
                    "care_database"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
        }
    }
}

