package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedCareRecord::class],
    version = 1,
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
                ).build().also { instance = it }
            }
        }
    }
}

