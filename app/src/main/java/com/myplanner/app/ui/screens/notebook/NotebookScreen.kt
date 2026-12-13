package com.myplanner.app.ui.screens.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.models.Notebook
import com.myplanner.app.ui.AppViewModelProvider
import com.myplanner.app.ui.components.ConfirmDialog
import com.myplanner.app.ui.components.NotebookDialog
import com.myplanner.app.ui.components.PlannerTopBar
import com.myplanner.app.util.DateUtils

private sealed interface NotebookDialogState {
    data object Create : NotebookDialogState

    data class Rename(val notebook: Notebook) : NotebookDialogState

    data class Delete(val notebook: Notebook) : NotebookDialogState
}

@Composable
fun NotebookScreen(
    onOpenSettings: () -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onNewNote: (notebookId: String?) -> Unit,
    viewModel: NotebookViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<NotebookDialogState?>(null) }

    Scaffold(
        topBar = { PlannerTopBar(title = "Notebook", onSettings = onOpenSettings) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNewNote(state.selectedNotebook?.id) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New note") },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { SearchField(query = state.query, onChange = viewModel::setQuery) }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.selectedNotebook == null,
                        onClick = { viewModel.selectNotebook(null) },
                        label = { Text("All") },
                    )
                    state.notebooks.forEach { notebook ->
                        FilterChip(
                            selected = state.selectedNotebook?.id == notebook.id,
                            onClick = { viewModel.selectNotebook(notebook.id) },
                            label = { Text(notebook.name) },
                        )
                    }
                    AssistChip(
                        onClick = { dialog = NotebookDialogState.Create },
                        label = { Text("New notebook") },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }
            }
            state.selectedNotebook?.let { notebook ->
                item {
                    Row {
                        TextButton(onClick = { dialog = NotebookDialogState.Rename(notebook) }) { Text("Rename notebook") }
                        TextButton(onClick = { dialog = NotebookDialogState.Delete(notebook) }) {
                            Text("Delete notebook", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            if (state.notes.isEmpty()) {
                item {
                    Text(
                        text = if (state.query.isNotBlank()) "No notes match your search." else "No notes yet. Tap New note to write one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp, horizontal = 4.dp),
                    )
                }
            }
            items(state.notes, key = { it.id }) { note ->
                NoteCard(note = note, notebookName = state.notebookName(note.notebookId), onClick = { onOpenNote(note.id) })
            }
        }
    }

    when (val current = dialog) {
        NotebookDialogState.Create ->
            NotebookDialog(item = null, onSave = { viewModel.createNotebook(it); dialog = null }, onDismiss = { dialog = null })
        is NotebookDialogState.Rename ->
            NotebookDialog(
                item = current.notebook,
                onSave = { viewModel.renameNotebook(current.notebook, it); dialog = null },
                onDismiss = { dialog = null },
            )
        is NotebookDialogState.Delete ->
            ConfirmDialog(
                title = "Delete \"${current.notebook.name}\"?",
                text = "The notes inside are kept. They just won't be in a notebook any more.",
                confirmLabel = "Delete",
                onConfirm = { viewModel.deleteNotebook(current.notebook.id); dialog = null },
                onDismiss = { dialog = null },
            )
        null -> Unit
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text("Search notes") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun NoteCard(note: Note, notebookName: String?, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                note.title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (note.body.isNotBlank()) {
                Text(
                    note.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (notebookName != null) {
                    Text(
                        notebookName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                Text(
                    DateUtils.shortDate(note.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
