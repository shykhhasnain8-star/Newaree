package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ReminderEntity::class, NamazMessagePresetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AreeDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun namazPresetDao(): NamazPresetDao

    companion object {
        @Volatile
        private var INSTANCE: AreeDatabase? = null

        fun getInstance(context: Context): AreeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AreeDatabase::class.java,
                    "aree_reminders.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
