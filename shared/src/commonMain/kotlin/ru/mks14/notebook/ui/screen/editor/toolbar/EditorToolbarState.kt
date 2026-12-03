package ru.mks14.notebook.ui.screen.editor.toolbar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.mks14.notebook.domain.model.NoteColor

sealed interface ToolbarMode {
    data object Formatting : ToolbarMode
    data object ColorPicker : ToolbarMode
}

class EditorToolbarState(initial: ToolbarMode = ToolbarMode.Formatting) {
    var mode: ToolbarMode by mutableStateOf(initial)
        private set

    var color: NoteColor by mutableStateOf(NoteColor.None)

    fun showColors() { mode = ToolbarMode.ColorPicker }
    fun showFormatting() { mode = ToolbarMode.Formatting }

    fun selectColor(currentColor: NoteColor) {
        color = currentColor
    }

}

@Composable
fun rememberEditorToolbarState() = remember { EditorToolbarState() }