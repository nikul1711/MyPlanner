package com.myplanner.app.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.myplanner.app.data.models.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY date, time")
    fun observeAll(): Flow<List<Reminder>>

    @Upsert
    suspend fun upsert(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: String)
}