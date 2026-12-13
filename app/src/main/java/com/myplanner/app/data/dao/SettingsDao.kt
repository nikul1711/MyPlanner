package com.myplanner.app.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.myplanner.app.data.models.Settings
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 0")
    fun observe(): Flow<Settings?>

    @Query("SELECT * FROM settings WHERE id = 0")
    suspend fun get(): Settings?

    @Upsert
    suspend fun upsert(settings: Settings)
}