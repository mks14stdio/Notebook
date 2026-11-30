package ru.mks14.notebook.ui.screen

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.mks14.notebook.domain.repository.NoteRepository
import kotlin.collections.emptyList
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    val searchState = TextFieldState()
    private val queryFlow = snapshotFlow { searchState.text.toString() }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val foundedNotes = queryFlow
        .debounce(300.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            noteRepository.observerNotes().map { notes ->
                if (query.isBlank()) {
                    emptyList()
                } else {
                    notes.filter { note ->
                        val cleanContent = note.content.replace(Regex("<[^>]*>"), "")
                        note.title.contains(query, ignoreCase = true) ||
                                cleanContent.contains(query, ignoreCase = true)
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}