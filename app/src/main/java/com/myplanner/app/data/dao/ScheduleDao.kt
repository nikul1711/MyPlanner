package com.myplanner.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.data.models.ScheduleDone
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ScheduleDao {
    @Query("SELECT * FROM schedule_items ORDER BY time")
    abstract fun observeItems(): Flow<List<Schedule>>

    @Query("SELECT * FROM schedule_done")
    abstract fun observeDone(): Flow<List<ScheduleDone>>

    @Upsert
    abstract suspend fun upsertItem(item: Schedule)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun markDone(done: ScheduleDone)

    @Query("DELETE FROM schedule_done WHERE date = :date AND itemId = :itemId")
    abstract suspend fun unmarkDone(date: String, itemId: String)

    @Query("DELETE FROM schedule_items WHERE id = :id")
    abstract suspend fun deleteItemRow(id: String)

    @Query("DELETE FROM schedule_done WHERE itemId = :id")
    abstract suspend fun deleteDoneFor(id: String)

    /** Deleting an item also deletes its "done" history. @Transaction makes both steps succeed or fail together. */
    @Transaction
    open suspend fun deleteItem(id: String) {
        deleteDoneFor(id)
        deleteItemRow(id)
    }
}
