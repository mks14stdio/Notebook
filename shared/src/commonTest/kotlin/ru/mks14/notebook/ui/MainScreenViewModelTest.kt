package ru.mks14.notebook.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.fake.FakeNoteRepository
import ru.mks14.notebook.ui.screen.MainScreenState
import ru.mks14.notebook.ui.screen.MainScreenViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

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