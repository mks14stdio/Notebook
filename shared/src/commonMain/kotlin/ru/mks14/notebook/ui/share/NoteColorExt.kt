package ru.mks14.notebook.ui.share

import androidx.compose.ui.graphics.Color
import ru.mks14.notebook.domain.model.NoteColor

fun NoteColor.toUIColor() = Color(this.value)
