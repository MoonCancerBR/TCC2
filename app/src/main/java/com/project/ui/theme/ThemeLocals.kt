package com.project.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

val LocalThemeToggle = staticCompositionLocalOf<() -> Unit> { {} }
val LocalIsDarkTheme = staticCompositionLocalOf { false }
