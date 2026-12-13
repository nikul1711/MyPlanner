package com.myplanner.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myplanner.app.data.models.Settings
import com.myplanner.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Used twice: by MainActivity to pick the theme, and by the Settings screen to change it. */
class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    /** Null until the first read from the database finishes. */
    val settings: StateFlow<Settings?> =
        repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch { repository.ensureDefaults() }
    }

    fun setName(name: String) = viewModelScope.launch {
        repository.update { it.copy(name = name.trim().ifEmpty { "Friend" }) }
    }

    fun setColorTheme(key: String) = viewModelScope.launch { repository.update { it.copy(colorTheme = key) } }

    fun setMode(mode: String) = viewModelScope.launch { repository.update { it.copy(mode = mode) } }

    fun deleteAllData() = viewModelScope.launch { repository.deleteAllData() }
}
