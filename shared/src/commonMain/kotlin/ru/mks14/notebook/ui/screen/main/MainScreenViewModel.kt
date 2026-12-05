package ru.mks14.notebook.ui.screen.main

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.note_deleted
import notebook.shared.generated.resources.undo
import org.jetbrains.compose.resources.getString
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.repository.NoteRepository

sealed interface MainScreenState {
    object Loading : MainScreenState
    data class Loaded(val notes: List<Note>) : MainScreenState
}

class MainScreenViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _currentNote = MutableStateFlow<Note?>(null)
    val currentNote: StateFlow<Note?> = _currentNote

    val snackbarHostState = SnackbarHostState()

    fun setCurrentNote(note: Note?) {
        _currentNote.value = note
    }

    fun togglePin() {
        val noteToPin = _currentNote.value ?: return
        _currentNote.value = null
        viewModelScope.launch {
            noteRepository.updatePinState(noteToPin.id, !noteToPin.pinned)

        }
    }

    fun deleteNote() {
        val noteToDelete = _currentNote.value ?: return
        _currentNote.value = null
        viewModelScope.launch {
            noteRepository.delete(noteToDelete.id)

            val (msg, action) = runCatching {
                getString(Res.string.note_deleted) to getString(Res.string.undo)
            }.getOrDefault("Note deleted" to "Undo")

            val result = snackbarHostState.showSnackbar(msg, action, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) {
                noteRepository.upsert(noteToDelete)
            }
        }
    }

    val state: StateFlow<MainScreenState> =
        noteRepository.observerNotes().map<List<Note>, MainScreenState> { notesList ->
            MainScreenState.Loaded(notesList)
        }.stateIn(
            initialValue = MainScreenState.Loading,
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000)
        )
}