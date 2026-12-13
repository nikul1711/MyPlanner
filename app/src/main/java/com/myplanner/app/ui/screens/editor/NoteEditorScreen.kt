package com.myplanner.app.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myplanner.app.ui.AppViewModelProvider
import com.myplanner.app.ui.components.ConfirmDialog
import com.myplanner.app.ui.components.PlannerDatePickerDialog
import com.myplanner.app.util.DateUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    onBack: () -> Unit,
    viewModel: NoteEditorViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showNotebookMenu by remember { mutableStateOf(false) }

    // The system back button and the arrow in the top bar both save the note first.
    BackHandler { viewModel.saveAndClose(onBack) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { viewModel.saveAndClose(onBack) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDelete = true }) { Icon(Icons.Filled.Delete, contentDescription = "Delete note") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().imePadding().padding(horizontal = 12.dp)) {
            TextField(
                value = viewModel.title,
                onValueChange = viewModel::onTitleChange,
                placeholder = { Text("Title", style = MaterialTheme.typography.headlineSmall) },
                textStyle = MaterialTheme.typography.headlineSmall,
                singleLine = true,
                colors = invisibleFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    AssistChip(
                        onClick = { showNotebookMenu = true },
                        label = { Text(notebooks.firstOrNull { it.id == viewModel.notebookId }?.name ?: "No notebook") },
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                    DropdownMenu(expanded = showNotebookMenu, onDismissRequest = { showNotebookMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("No notebook") },
                            onClick = { viewModel.onNotebookChange(null); showNotebookMenu = false },
                        )
                        notebooks.forEach { notebook ->
                            DropdownMenuItem(
                                text = { Text(notebook.name) },
                                onClick = { viewModel.onNotebookChange(notebook.id); showNotebookMenu = false },
                            )
                        }
                    }
                }
                AssistChip(onClick = { showDatePicker = true }, label = { Text(DateUtils.shortDate(viewModel.date)) })
            }
            TextField(
                value = viewModel.body,
                onValueChange = viewModel::onBodyChange,
                placeholder = { Text("Start writing...", style = MaterialTheme.typography.bodyLarge) },
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = invisibleFieldColors(),
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        }
    }

    if (showDatePicker) {
        PlannerDatePickerDialog(
            initial = LocalDate.parse(viewModel.date),
            onConfirm = { viewModel.onDateChange(it.toString()); showDatePicker = false },
            onDismiss = { showDatePicker = false },
        )
    }
    if (showDelete) {
        ConfirmDialog(
            title = "Delete this note?",
            text = "This can't be undone.",
            confirmLabel = "Delete",
            onConfirm = { showDelete = false; viewModel.delete(onBack) },
            onDismiss = { showDelete = false },
        )
    }
}

/** A text field with no box or underline, so it looks like writing on a page. */
@Composable
private fun invisibleFieldColors() =
    TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )
