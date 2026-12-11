package ru.mks14.notebook.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.NoteRepository

/**
 * Фейковый in-memory репозиторий для тестирования ViewModel и бизнес-логики.
 */
class FakeNoteRepository(
    initialNotes: List<Note> = emptyList()
) : NoteRepository {

    private val notesFlow = MutableStateFlow<List<Note>>(initialNotes)

    override suspend fun updatePinState(noteId: NoteId, pin: Boolean) {
        val current = notesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == noteId }
        if (index >= 0) {
            current[index] = current[index].copy(pinned = pin)
            notesFlow.value = current
        }
    }

    override fun observerNotes(): Flow<List<Note>> = notesFlow

    override fun observerNote(noteId: NoteId): Flow<Note?> {
        return notesFlow.map { list -> list.find { it.id == noteId } }
    }

    override suspend fun upsert(note: Note) {
        val current = notesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == note.id }
        if (index >= 0) {
            current[index] = note
        } else {
            current.add(note)
        }
        notesFlow.value = current
    }

    override suspend fun delete(noteId: NoteId) {
        val current = notesFlow.value.toMutableList()
        current.removeAll { it.id == noteId }
        notesFlow.value = current
    }
}