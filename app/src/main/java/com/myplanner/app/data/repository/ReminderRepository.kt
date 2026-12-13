package com.myplanner.app.data.repository

import com.myplanner.app.data.dao.ReminderDao
import com.myplanner.app.data.models.Reminder

class ReminderRepository(private val dao: ReminderDao) {
    val reminders = dao.observeAll()

    suspend fun save(reminder: Reminder) = dao.upsert(reminder)

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun setDone(reminder: Reminder, done: Boolean) = dao.upsert(reminder.copy(done = done))
}