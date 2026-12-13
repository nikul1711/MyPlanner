package com.myplanner.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.myplanner.app.ui.screens.calendar.CalendarScreen
import com.myplanner.app.ui.screens.editor.NoteEditorScreen
import com.myplanner.app.ui.screens.notebook.NotebookScreen
import com.myplanner.app.ui.screens.settings.SettingsScreen
import com.myplanner.app.ui.screens.today.TodayScreen

/** Every screen has a route: a short text address, like a web page URL. */
object Routes {
    const val TODAY = "today"
    const val CALENDAR = "calendar"
    const val NOTEBOOK = "notebook"
    const val SETTINGS = "settings"

    /** The note editor takes the note id in the path and a starting date and notebook as optional extras. */
    const val NOTE = "note/{noteId}?date={date}&notebook={notebook}"

    /** Builds the address for the editor. Use noteId = "new" to create a note. */
    fun note(noteId: String = "new", date: String = "", notebook: String = "") =
        "note/$noteId?date=$date&notebook=$notebook"
}

/** The three tabs in the bottom bar. */
private enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    Today(Routes.TODAY, "Today", Icons.Filled.CheckCircle),
    Calendar(Routes.CALENDAR, "Calendar", Icons.Filled.DateRange),
    Notebook(Routes.NOTEBOOK, "Notebook", Icons.Filled.Create),
}

@Composable
fun PlannerApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        // The bottom bar only shows on the three main screens, not in Settings or the note editor.
        bottomBar = {
            if (BottomTab.entries.any { it.route == currentRoute }) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navController.switchTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenNotebook = { navController.switchTab(Routes.NOTEBOOK) },
                )
            }
            composable(Routes.CALENDAR) {
                CalendarScreen(
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenNote = { navController.navigate(Routes.note(it)) },
                    onNewNote = { date -> navController.navigate(Routes.note(date = date)) },
                )
            }
            composable(Routes.NOTEBOOK) {
                NotebookScreen(
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenNote = { navController.navigate(Routes.note(it)) },
                    onNewNote = { notebookId -> navController.navigate(Routes.note(notebook = notebookId.orEmpty())) },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.NOTE,
                arguments = listOf(
                    navArgument("noteId") { type = NavType.StringType },
                    navArgument("date") { type = NavType.StringType; defaultValue = "" },
                    navArgument("notebook") { type = NavType.StringType; defaultValue = "" },
                ),
            ) {
                NoteEditorScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

/** Switch between bottom tabs without piling up a long back stack. */
private fun NavHostController.switchTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
