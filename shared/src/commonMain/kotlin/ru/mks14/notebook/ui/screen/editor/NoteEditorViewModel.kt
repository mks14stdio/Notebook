package ru.mks14.notebook.ui.screen.editor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohamedrejeb.richeditor.model.RichTextState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.NoteRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

class NoteEditorViewModel(
    private val noteId: NoteId,
    private val noteRepository: NoteRepository,
    private val appScope: CoroutineScope
) : ViewModel() {

    val contentState = RichTextState()
    val titleState = TextFieldState()

    private var currentNote: Note? = null
    private var isInitialized = false
    private val persistMutex = Mutex()

    init {
        viewModelScope.launch {
            val note = noteRepository.observerNote(noteId).first()
            if (note != null) {
                currentNote = note
                titleState.edit { replace(0, length, note.title) }
                contentState.setHtml(note.content)
            }
            isInitialized = true
            startAutoSave()
        }
    }

    fun saveOrDeleteNote(onFinished: () -> Unit) {
        viewModelScope.launch {
            persist(titleState.text.toString(), contentState.toHtml())
            onFinished()
        }
    }

    @OptIn(FlowPreview::class)
    private fun startAutoSave() {
        viewModelScope.launch {
            combine(
                snapshotFlow { titleState.text.toString() },
                snapshotFlow { contentState.toHtml() }
            ) { title, content ->
                Pair(title, content)
            }
                .debounce(1000.milliseconds)
                .collect { (title, content) ->
                    if (!isInitialized) return@collect
                    persist(title, content)
                }
        }
    }

    private suspend fun persist(title: String, content: String) = persistMutex.withLock {
        if (!isInitialized) return@withLock

        val isEmpty = title.isBlank() && (content.isBlank() || contentState.annotatedString.text.isBlank())

        if (isEmpty) {
            currentNote?.let {
                noteRepository.delete(it.id)
                currentNote = null
            }
        } else {
            val noteToSave = currentNote?.copy(
                title = title,
                content = content,
                updatedAt = Clock.System.now()
            ) ?: Note.create(noteId = noteId, title = title, content = content)

            noteRepository.upsert(noteToSave)
            currentNote = noteToSave
        }
    }

    override fun onCleared() {
        super.onCleared()
        val title = titleState.text.toString()
        val content = contentState.toHtml()
        appScope.launch {
            persist(title, content)
        }
    }
}