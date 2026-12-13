package com.myplanner.app.data.repository

import com.myplanner.app.data.dao.NoteDao
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.models.Notebook

class NoteRepository(private val dao: NoteDao) {
    val notes = dao.observeNotes()
    val notebooks = dao.observeNotebooks()

    suspend fun getNote(id: String) = dao.getNote(id)

    suspend fun saveNote(note: Note) = dao.upsertNote(note)

    suspend fun deleteNote(id: String) = dao.deleteNote(id)

    suspend fun saveNotebook(notebook: Notebook) = dao.upsertNotebook(notebook)

    suspend fun deleteNotebook(id: String) = dao.deleteNotebook(id)
}