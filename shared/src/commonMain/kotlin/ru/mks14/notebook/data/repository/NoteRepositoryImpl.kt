package ru.mks14.notebook.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.mks14.notebook.data.db.toDomain
import ru.mks14.notebook.db.AppDataBase
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.NoteRepository

class NoteRepositoryImpl(private val db: AppDataBase) : NoteRepository {

    override suspend fun updatePinState(
        noteId: NoteId,
        pin: Boolean
    ) {
        db.noteQueries.updatePinned(pin.toLong(), noteId.value)
    }


    override fun observerNotes(): Flow<List<Note>> = db.noteQueries.selectAll().asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
            list.map { entity ->
                entity.toDomain()
            }
        }

    override fun observerNote(noteId: NoteId): Flow<Note?> {
        return db.noteQueries.selectById(noteId.value)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { entity ->
                entity?.toDomain()
            }
    }

    override suspend fun upsert(note: Note) {
        db.noteQueries.upsert(
            id = note.id.value,
            title = note.title,
            color = note.color.name,
            content = note.content,
            pinned = note.pinned.toLong(),
            createdAt = note.createdAt.toEpochMilliseconds(),
            updatedAt = note.updatedAt.toEpochMilliseconds()
        )
    }

    override suspend fun delete(noteId: NoteId) {
        db.noteQueries.deleteById(noteId.value)
    }
}

private fun Boolean.toLong(): Long = if (this) 1L else 0L