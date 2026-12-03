package ru.mks14.notebook.ui

import androidx.compose.runtime.Composable
import ru.mks14.notebook.ui.navigation.AppNavHost
import ru.mks14.notebook.ui.theme.NotebookTheme


@Composable
fun App() {
    NotebookTheme {
        AppNavHost()
    }
}