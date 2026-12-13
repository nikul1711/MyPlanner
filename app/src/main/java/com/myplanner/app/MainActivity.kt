package com.myplanner.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myplanner.app.ui.AppViewModelProvider
import com.myplanner.app.ui.navigation.PlannerApp
import com.myplanner.app.ui.screens.settings.SettingsViewModel
import com.myplanner.app.ui.theme.PlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            settings?.let {
                PlannerTheme(colorTheme = it.colorTheme, mode = it.mode) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { PlannerApp() }
                }
            }
        }
    }
}
