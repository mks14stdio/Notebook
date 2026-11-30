package ru.mks14.notebook.domain.model

import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class Note(
    val id: NoteId,
    val title: String,
    val content: String,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    init {
        require(updatedAt >= createdAt) {
            "updatedAt cannot be earlier than createdAt"
        }
    }

    companion object {
        fun create(title: String, content: String, noteId: NoteId): Note {
            val now = Clock.System.now()
            return Note(id = noteId, title = title, content = content,
                createdAt = now, updatedAt = now
                )
        }
    }
}