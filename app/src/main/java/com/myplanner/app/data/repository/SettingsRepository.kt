package com.myplanner.app.data.repository

import com.myplanner.app.data.AppDatabase
import com.myplanner.app.data.dao.SettingsDao
import com.myplanner.app.data.models.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SettingsRepository(private val db: AppDatabase) {
    private val dao: SettingsDao = db.settingsDao()
    val settings = dao.observe()

    /** Creates the settings row the first time the app runs. */
    suspend fun ensureDefaults() {
        if (dao.get() == null) dao.upsert(Settings())
    }

    suspend fun update(change: (Settings) -> Settings) {
        dao.upsert(change(dao.get() ?: Settings()))
    }

    /** Deletes everything the user added, but keeps their name and appearance choices. */
    suspend fun deleteAllData() = withContext(Dispatchers.IO) {
        val keep = dao.get() ?: Settings()
        db.clearAllTables()
        dao.upsert(keep)
    }
}