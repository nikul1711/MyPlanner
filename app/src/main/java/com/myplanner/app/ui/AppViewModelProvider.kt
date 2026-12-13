package com.myplanner.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.myplanner.app.PlannerApplication
import com.myplanner.app.ui.screens.calendar.CalendarViewModel
import com.myplanner.app.ui.screens.editor.NoteEditorViewModel
import com.myplanner.app.ui.screens.notebook.NotebookViewModel
import com.myplanner.app.ui.screens.settings.SettingsViewModel
import com.myplanner.app.ui.screens.today.TodayViewModel

/**
 * Tells Android how to create each ViewModel. A ViewModel that needs repositories can't be built with an empty
 * constructor, so we hand it the repositories from the app container here.
 */
object AppViewModelProvider {
    val Factory =
        viewModelFactory {
            initializer {
                val c = plannerApplication().container
                TodayViewModel(c.settingsRepository, c.scheduleRepository, c.reminderRepository, c.noteRepository)
            }
            initializer {
                val c = plannerApplication().container
                CalendarViewModel(c.scheduleRepository, c.reminderRepository, c.noteRepository)
            }
            initializer { NotebookViewModel(plannerApplication().container.noteRepository) }
            initializer {
                val handle: SavedStateHandle = createSavedStateHandle() // holds the navigation arguments
                NoteEditorViewModel(handle, plannerApplication().container.noteRepository)
            }
            initializer { SettingsViewModel(plannerApplication().container.settingsRepository) }
        }
}

private fun CreationExtras.plannerApplication(): PlannerApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PlannerApplication
