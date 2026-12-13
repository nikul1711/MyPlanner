package com.myplanner.app

import android.app.Application
import android.content.Context
import com.myplanner.app.data.AppDatabase
import com.myplanner.app.data.repository.NoteRepository
import com.myplanner.app.data.repository.ReminderRepository
import com.myplanner.app.data.repository.ScheduleRepository
import com.myplanner.app.data.repository.SettingsRepository

class PlannerApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)

    val settingsRepository = SettingsRepository(database)
    val scheduleRepository = ScheduleRepository(database.scheduleDao())
    val reminderRepository = ReminderRepository(database.reminderDao())
    val noteRepository = NoteRepository(database.noteDao())
}
