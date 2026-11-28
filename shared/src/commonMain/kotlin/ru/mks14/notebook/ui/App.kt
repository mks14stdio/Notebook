package ru.mks14.notebook.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import ru.mks14.notebook.ui.navigation.AppNavHost


@Composable
fun App() {
    MaterialTheme {
        AppNavHost()
    }
}