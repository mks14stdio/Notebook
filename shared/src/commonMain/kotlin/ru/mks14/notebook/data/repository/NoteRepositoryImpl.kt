package ru.mks14.notebook.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import ru.mks14.notebook.data.db.toDomain
import ru.mks14.notebook.db.AppDataBase
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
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


    override fun observerNotes(): Flow<List<Note>> {
        val notesFlow = db.noteQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)

        val hashtagsByNoteIdFlow = db.note_hashtag_refQueries.selectAllWithHashtags()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { rows ->
                rows.groupBy(
                    keySelector = { it.note_id },
                    valueTransform = { HashTag(id = HashTagId(it.id), value = it.value_) }
                )
            }

        return combine(notesFlow, hashtagsByNoteIdFlow) { notes, hashtagsByNoteId ->
            notes.map { entity -> entity.toDomain(hashtagsByNoteId[entity.id].orEmpty()) }
        }
    }

    override fun observerNote(noteId: NoteId): Flow<Note?> {
        val noteFlow = db.noteQueries
            .selectById(noteId.value)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)

        val hashtagsFlow = db.note_hashtag_refQueries
            .selectHashtagsByNoteId(noteId.value)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { rows ->
                rows.map { HashTag(id = HashTagId(it.id), value = it.value_) }
            }

        return combine(noteFlow, hashtagsFlow) { entity, hashtags ->
            entity?.toDomain(hashtags)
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