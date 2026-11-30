package ru.mks14.notebook.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import ru.mks14.notebook.domain.model.NoteId

@Serializable
sealed interface Route : NavKey
@Serializable
data object Home : Route

@Serializable
data class NoteEditor(val noteId: NoteId) : Route

@Serializable
data object Search : Route
