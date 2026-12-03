package ru.mks14.notebook

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.NoteRepository
import ru.mks14.notebook.ui.screen.MainScreenState
import ru.mks14.notebook.ui.screen.MainScreenViewModel
import ru.mks14.notebook.ui.screen.NoteEditorViewModel
import ru.mks14.notebook.ui.screen.SearchViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Фейковый in-memory репозиторий для тестирования ViewModel и бизнес-логики.
 */
class FakeNoteRepository(
    initialNotes: List<Note> = emptyList()
) : NoteRepository {

    private val notesFlow = MutableStateFlow<List<Note>>(initialNotes)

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

@OptIn(ExperimentalCoroutinesApi::class)
class NoteTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updatedAt earlier than createdAt throws exception`() {
        val now = Clock.System.now()
        assertFailsWith<IllegalArgumentException> {
            Note(NoteId("1"), "Заголовок", "Текст", now, now - 1.seconds)
        }
    }

    @Test
    fun `create note via factory creates valid note`() {
        val noteId = NoteId("id-123")
        val note = Note.create(title = "Покупки", content = "Хлеб, молоко", noteId = noteId)

        assertEquals("id-123", note.id.value)
        assertEquals("Покупки", note.title)
        assertEquals("Хлеб, молоко", note.content)
        assertTrue(note.updatedAt >= note.createdAt)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state reflects notes from repository`() = runTest {
        val note1 = Note.create("Заметка 1", "Контент 1", NoteId("1"))
        val note2 = Note.create("Заметка 2", "Контент 2", NoteId("2"))
        val repository = FakeNoteRepository(listOf(note1, note2))

        val viewModel = MainScreenViewModel(repository)

        backgroundScope.launch { viewModel.state.collect() }

        val state = viewModel.state.first { it is MainScreenState.Loaded } as MainScreenState.Loaded

        assertEquals(2, state.notes.size)
        assertEquals("Заметка 1", state.notes[0].title)
        assertEquals("Заметка 2", state.notes[1].title)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty query returns empty list`() = runTest {
        val note = Note.create("Купить молоко", "Список продуктов", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = SearchViewModel(repository)
        backgroundScope.launch { viewModel.foundedNotes.collect() }
        advanceUntilIdle()

        val result = viewModel.foundedNotes.value
        assertTrue(result.isEmpty())
    }

    @Test
    fun `search filters notes by title and content case-insensitively`() = runTest {
        val note1 = Note.create("Покупки", "Купить молоко и яйца", NoteId("1"))
        val note2 = Note.create("Работа", "Завершить проект на Kotlin", NoteId("2"))
        val repository = FakeNoteRepository(listOf(note1, note2))

        val viewModel = SearchViewModel(repository)
        backgroundScope.launch { viewModel.foundedNotes.collect() }

        viewModel.searchState.edit { replace(0, length, "молоко") }
        advanceTimeBy(350.milliseconds)
        advanceUntilIdle()

        val results = viewModel.foundedNotes.value
        assertEquals(1, results.size)
        assertEquals("Покупки", results[0].title)
    }

    @Test
    fun `search query matching no notes returns empty list`() = runTest {
        val note = Note.create("Заметка", "Контент", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = SearchViewModel(repository)
        backgroundScope.launch { viewModel.foundedNotes.collect() }

        viewModel.searchState.edit { replace(0, length, "НесуществующийТекст") }
        advanceTimeBy(350.milliseconds)
        advanceUntilIdle()

        val results = viewModel.foundedNotes.value
        assertTrue(results.isEmpty())
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NoteEditorViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads existing note into editor state`() = runTest {
        val noteId = NoteId("note-1")
        val existingNote = Note.create("Старый заголовок", "Старый контент", noteId)
        val repository = FakeNoteRepository(listOf(existingNote))

        val viewModel = NoteEditorViewModel(noteId, repository, backgroundScope)
        advanceUntilIdle()

        assertEquals("Старый заголовок", viewModel.titleState.text.toString())
    }

    @Test
    fun `saveOrDeleteNote updates repository for non-empty note`() = runTest {
        val noteId = NoteId("note-1")
        val repository = FakeNoteRepository()

        val viewModel = NoteEditorViewModel(noteId, repository, backgroundScope)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "Новая заметка") }

        var finished = false
        viewModel.saveOrDeleteNote { finished = true }
        advanceUntilIdle()

        assertTrue(finished)
        val savedNote = repository.observerNote(noteId).first()
        assertNotNull(savedNote)
        assertEquals("Новая заметка", savedNote.title)
    }

    @Test
    fun `saveOrDeleteNote deletes empty existing note`() = runTest {
        val noteId = NoteId("note-1")
        val existingNote = Note.create("Удаляемая заметка", "Контент", noteId)
        val repository = FakeNoteRepository(listOf(existingNote))

        val viewModel = NoteEditorViewModel(noteId, repository, backgroundScope)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "") }
        viewModel.contentState.setHtml("")

        viewModel.saveOrDeleteNote { }
        advanceUntilIdle()

        val noteInRepo = repository.observerNote(noteId).first()
        assertNull(noteInRepo)
    }
}