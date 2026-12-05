package ru.mks14.notebook.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.fake.FakeNoteRepository
import ru.mks14.notebook.ui.screen.main.MainScreenState
import ru.mks14.notebook.ui.screen.main.MainScreenViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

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

    @Test
    fun `setCurrentNote updates currentNote state`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = MainScreenViewModel(repository)

        val note = Note.create("Тест", "Контент", NoteId("1"))
        viewModel.setCurrentNote(note)
        assertEquals(note, viewModel.currentNote.value)

        viewModel.setCurrentNote(null)
        assertNull(viewModel.currentNote.value)
    }

    @Test
    fun `deleteNote removes currentNote from repository and resets state`() = runTest {
        val note = Note.create("Удаляемая заметка", "Контент", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = MainScreenViewModel(repository)
        viewModel.setCurrentNote(note)

        viewModel.deleteNote()
        advanceUntilIdle()

        assertNull(viewModel.currentNote.value)
        val noteInRepo = repository.observerNote(note.id).first()
        assertNull(noteInRepo)
    }

    @Test
    fun `deleteNote does nothing when currentNote is null`() = runTest {
        val note = Note.create("Существующая заметка", "Контент", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = MainScreenViewModel(repository)
        viewModel.deleteNote()
        advanceUntilIdle()

        val noteInRepo = repository.observerNote(note.id).first()
        assertNotNull(noteInRepo)
    }

    @Test
    fun `togglePin pins unpinned note and clears currentNote`() = runTest {
        val note = Note.create("Заметка", "Контент", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = MainScreenViewModel(repository)
        viewModel.setCurrentNote(note)
        viewModel.togglePin()
        advanceUntilIdle()

        assertNull(viewModel.currentNote.value)
        val noteInRepo = repository.observerNote(note.id).first()
        assertNotNull(noteInRepo)
        assertTrue(noteInRepo.pinned)
    }

    @Test
    fun `togglePin unpins pinned note and clears currentNote`() = runTest {
        val note = Note.create("Закреплённая заметка", "Контент", NoteId("1")).copy(pinned = true)
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = MainScreenViewModel(repository)
        viewModel.setCurrentNote(note)
        viewModel.togglePin()
        advanceUntilIdle()

        assertNull(viewModel.currentNote.value)
        val noteInRepo = repository.observerNote(note.id).first()
        assertNotNull(noteInRepo)
        assertFalse(noteInRepo.pinned)
    }

    @Test
    fun `togglePin does nothing when currentNote is null`() = runTest {
        val note = Note.create("Существующая заметка", "Контент", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = MainScreenViewModel(repository)
        viewModel.togglePin()
        advanceUntilIdle()

        val noteInRepo = repository.observerNote(note.id).first()
        assertNotNull(noteInRepo)
        assertFalse(noteInRepo.pinned)
    }

    @Test
    fun `togglePin is reflected in state after pinning`() = runTest {
        val note = Note.create("Заметка", "Контент", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = MainScreenViewModel(repository)
        backgroundScope.launch { viewModel.state.collect() }

        viewModel.setCurrentNote(note)
        viewModel.togglePin()
        advanceUntilIdle()

        val state = viewModel.state.first { it is MainScreenState.Loaded } as MainScreenState.Loaded
        val pinnedNote = state.notes.first { it.id == note.id }
        assertTrue(pinnedNote.pinned)
    }
}