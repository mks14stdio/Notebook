package ru.mks14.notebook.domain.model

import kotlin.time.Clock
import kotlin.time.Instant

data class Note(
    val id: NoteId,
    val title: String,
    val content: String,
    val color: NoteColor = NoteColor.None,
    val createdAt: Instant,
    val updatedAt: Instant,
    val hashtags: List<HashTag> = emptyList(),
    val pinned: Boolean = false,
) {
    init {
        require(updatedAt >= createdAt) {
            "updatedAt cannot be earlier than createdAt"
        }
    }

    companion object {
        fun create(title: String, content: String, noteId: NoteId, color: NoteColor = NoteColor.None): Note {
            val now = Clock.System.now()
            return Note(id = noteId, title = title, content = content,
                createdAt = now, updatedAt = now, color = color
                )
        }
    }
}