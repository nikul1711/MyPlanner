package com.myplanner.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.myplanner.app.data.dao.NoteDao
import com.myplanner.app.data.dao.ReminderDao
import com.myplanner.app.data.dao.ScheduleDao
import com.myplanner.app.data.dao.SettingsDao
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.models.Notebook
import com.myplanner.app.data.models.Reminder
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.data.models.ScheduleDone
import com.myplanner.app.data.models.Settings

@Database(
    entities = [
        Settings::class,
        Notebook::class,
        Note::class,
        Schedule::class,
        ScheduleDone::class,
        Reminder::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun reminderDao(): ReminderDao
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "planner.db")
                    .build()
                    .also { instance = it }
            }
    }
}
