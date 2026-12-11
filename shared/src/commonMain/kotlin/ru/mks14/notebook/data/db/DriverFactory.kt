package ru.mks14.notebook.data.db

import app.cash.sqldelight.db.SqlDriver
import ru.mks14.notebook.db.NoteEntity
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import kotlin.time.Instant

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun NoteEntity.toDomain(hashtags: List<HashTag> = emptyList()): Note {
    val parsedColor = runCatching { NoteColor.valueOf(this.color) }.getOrDefault(NoteColor.None)
    return Note(
        id = NoteId(this.id),
        title = this.title,
        color = parsedColor,
        content = this.content,
        pinned = this.pinned != 0L,
        createdAt = Instant.fromEpochMilliseconds(this.createdAt),
        updatedAt = Instant.fromEpochMilliseconds(this.updatedAt),
        hashtags = hashtags,
    )
}

