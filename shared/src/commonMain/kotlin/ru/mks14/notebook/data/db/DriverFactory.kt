package ru.mks14.notebook.data.db

import app.cash.sqldelight.db.SqlDriver
import ru.mks14.notebook.db.NoteEntity
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import kotlin.time.Instant

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun NoteEntity.toDomain(): Note {
    return Note(
        id = NoteId(this.id),
        title = this.title,
        content = this.content,
        createdAt = Instant.fromEpochMilliseconds(this.createdAt),
        updatedAt = Instant.fromEpochMilliseconds(this.updatedAt)
    )
}

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = this.id.value,
        title = this.title,
        content = this.content,
        createdAt = this.createdAt.toEpochMilliseconds(),
        updatedAt = this.updatedAt.toEpochMilliseconds()
    )
}