package com.myplanner.app.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.models.Notebook
import kotlinx.coroutines.flow.Flow

@Dao
abstract class NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    abstract fun observeNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    abstract suspend fun getNote(id: String): Note?

    @Upsert
    abstract suspend fun upsertNote(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    abstract suspend fun deleteNote(id: String)

    @Query("SELECT * FROM notebooks ORDER BY createdAt")
    abstract fun observeNotebooks(): Flow<List<Notebook>>

    @Upsert
    abstract suspend fun upsertNotebook(notebook: Notebook)

    @Query("DELETE FROM notebooks WHERE id = :id")
    abstract suspend fun deleteNotebookRow(id: String)

    @Query("UPDATE notes SET notebookId = NULL WHERE notebookId = :id")
    abstract suspend fun detachNotes(id: String)

    /** Deleting a notebook keeps its notes: they just move out of the notebook. */
    @Transaction
    open suspend fun deleteNotebook(id: String) {
        detachNotes(id)
        deleteNotebookRow(id)
    }
}
