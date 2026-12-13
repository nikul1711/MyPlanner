package com.myplanner.app.data.repository

import com.myplanner.app.data.dao.ScheduleDao
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.data.models.ScheduleDone

class ScheduleRepository(private val dao: ScheduleDao) {
    val items = dao.observeItems()
    val done = dao.observeDone()

    suspend fun save(item: Schedule) = dao.upsertItem(item)

    suspend fun delete(id: String) = dao.deleteItem(id)

    suspend fun setDone(date: String, itemId: String, done: Boolean) {
        if (done) dao.markDone(ScheduleDone(date, itemId)) else dao.unmarkDone(date, itemId)
    }
}