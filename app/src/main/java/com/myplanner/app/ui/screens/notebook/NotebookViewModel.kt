package com.myplanner.app.ui.screens.notebook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.models.Notebook
import com.myplanner.app.data.repository.NoteRepository
import com.myplanner.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotebookUiState(
    val notebooks: List<Notebook> = emptyList(),
    val selectedNotebook: Notebook? = null,
    val query: String = "",
    val notes: List<Note> = emptyList(),
) {
    fun notebookName(id: String?): String? = notebooks.firstOrNull { it.id == id }?.name
}

class NotebookViewModel(private val repository: NoteRepository) : ViewModel() {

    private val selectedId = MutableStateFlow<String?>(null)
    private val query = MutableStateFlow("")

    val uiState: StateFlow<NotebookUiState> =
        combine(repository.notebooks, repository.notes, selectedId, query) { notebooks, notes, selectedId, query ->
            val selected = notebooks.firstOrNull { it.id == selectedId }
            val filtered =
                notes
                    .filter { selected == null || it.notebookId == selected.id }
                    .filter { query.isBlank() || it.title.contains(query, true) || it.body.contains(query, true) }
            NotebookUiState(notebooks, selected, query, filtered)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotebookUiState())

    fun selectNotebook(id: String?) {
        selectedId.value = id
    }

    fun setQuery(text: String) {
        query.value = text
    }

    fun createNotebook(name: String) = viewModelScope.launch {
        val notebook = Notebook(DateUtils.newId(), name.trim(), System.currentTimeMillis())
        repository.saveNotebook(notebook)
        selectedId.value = notebook.id
    }

    fun renameNotebook(notebook: Notebook, name: String) = viewModelScope.launch {
        repository.saveNotebook(notebook.copy(name = name.trim()))
    }

    fun deleteNotebook(id: String) = viewModelScope.launch {
        repository.deleteNotebook(id)
        if (selectedId.value == id) selectedId.value = null
    }
}
