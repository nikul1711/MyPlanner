package com.myplanner.app.ui.screens.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.repository.NoteRepository
import com.myplanner.app.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository,
) : ViewModel() {

    private val argId: String = savedStateHandle["noteId"] ?: "new"
    private val noteId: String = if (argId == "new") DateUtils.newId() else argId
    private var existsInDatabase = argId != "new"
    private var loaded = argId == "new"
    private var saveJob: Job? = null

    // mutableStateOf makes these fields "observable": the text field redraws when they change.
    var title by mutableStateOf("")
        private set
    var body by mutableStateOf("")
        private set
    var date by mutableStateOf(savedStateHandle.get<String>("date")?.takeIf { it.isNotBlank() } ?: DateUtils.today().toString())
        private set
    var notebookId by mutableStateOf(savedStateHandle.get<String>("notebook")?.takeIf { it.isNotBlank() })
        private set

    val notebooks = repository.notebooks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        if (!loaded) {
            viewModelScope.launch {
                repository.getNote(noteId)?.let {
                    title = it.title
                    body = it.body
                    date = it.date
                    notebookId = it.notebookId
                }
                loaded = true
            }
        }
    }

    fun onTitleChange(value: String) {
        title = value
        saveSoon()
    }

    fun onBodyChange(value: String) {
        body = value
        saveSoon()
    }

    fun onDateChange(value: String) {
        date = value
        saveSoon()
    }

    fun onNotebookChange(value: String?) {
        notebookId = value
        saveSoon()
    }

    /** Autosave: wait 300 ms after the last keystroke, then write to the database. */
    private fun saveSoon() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(300)
            save(deleteIfBlank = false)
        }
    }

    private suspend fun save(deleteIfBlank: Boolean) {
        if (!loaded) return
        if (title.isBlank() && body.isBlank()) {
            // An empty note is never kept.
            if (deleteIfBlank && existsInDatabase) {
                repository.deleteNote(noteId)
                existsInDatabase = false
            }
            return
        }
        repository.saveNote(
            Note(
                noteId,
                notebookId,
                title.trim(),
                body,
                date,
                System.currentTimeMillis()
            )
        )
        existsInDatabase = true
    }

    /** Save right now, then run [onDone] (the screen uses it to navigate back). */
    fun saveAndClose(onDone: () -> Unit) {
        saveJob?.cancel()
        viewModelScope.launch {
            save(deleteIfBlank = true)
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        saveJob?.cancel()
        viewModelScope.launch {
            if (existsInDatabase) repository.deleteNote(noteId)
            existsInDatabase = false
            onDone()
        }
    }
}
