package com.myplanner.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** The colour themes the user can pick in Settings. To add a theme: add a value here and a case in [schemeFor]. */
enum class ColorTheme(val key: String, val label: String, val description: String) {
    Purple("purple", "Baseline Purple", "Calm and classic"),
    Green("green", "Fresh Green", "Natural and light"),
    Indigo("indigo", "Indigo Expressive", "Bold and rounded"),
    Dynamic("dynamic", "Dynamic", "Colours from your wallpaper"),
    ;

    companion object {
        fun fromKey(key: String): ColorTheme = entries.firstOrNull { it.key == key } ?: Purple

        /** Dynamic colour needs Android 12 (API 31) or newer. */
        val dynamicSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }
}

/** Light, Dark or follow the phone. */
object ThemeMode {
    const val SYSTEM = "system"
    const val LIGHT = "light"
    const val DARK = "dark"
}

/** Three colours shown as a preview swatch in Settings. */
fun ColorTheme.swatch(): List<Color> =
    when (this) {
        ColorTheme.Purple -> listOf(PurpleLight.primary, PurpleLight.primaryContainer, PurpleLight.tertiaryContainer)
        ColorTheme.Green -> listOf(GreenLight.primary, GreenLight.primaryContainer, GreenLight.tertiaryContainer)
        ColorTheme.Indigo -> listOf(IndigoLight.primary, IndigoLight.primaryContainer, IndigoLight.tertiaryContainer)
        ColorTheme.Dynamic -> listOf(Color(0xFF7C5CFA), Color(0xFFFFD0A8), Color(0xFF5CD1B5))
    }

@Composable
private fun schemeFor(theme: ColorTheme, dark: Boolean): ColorScheme {
    val context = LocalContext.current
    return when (theme) {
        ColorTheme.Purple -> if (dark) PurpleDark else PurpleLight
        ColorTheme.Green -> if (dark) GreenDark else GreenLight
        ColorTheme.Indigo -> if (dark) IndigoDark else IndigoLight
        ColorTheme.Dynamic ->
            if (ColorTheme.dynamicSupported) {
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else if (dark) {
                PurpleDark
            } else {
                PurpleLight
            }
    }
}

/** Wrap the whole app in this. Everything inside reads colours from [MaterialTheme.colorScheme]. */
@Composable
fun PlannerTheme(colorTheme: String, mode: String, content: @Composable () -> Unit) {
    val dark =
        when (mode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            else -> isSystemInDarkTheme()
        }
    val scheme = schemeFor(ColorTheme.fromKey(colorTheme), dark)

    // Make the status bar and navigation bar icons readable on the chosen background.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    MaterialTheme(colorScheme = scheme, content = content)
}
