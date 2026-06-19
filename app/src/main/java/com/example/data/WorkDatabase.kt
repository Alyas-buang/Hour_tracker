package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WorkLog::class], version = 1, exportSchema = false)
abstract class WorkDatabase : RoomDatabase() {
    abstract fun workLogDao(): WorkLogDao

    companion object {
        @Volatile
        private var INSTANCE: WorkDatabase? = null

        fun getDatabase(context: Context): WorkDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorkDatabase::class.java,
                    "work_hours_database"
                )
                .fallbackToDestructiveMigration() // Avoid crash on schema change during development
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
