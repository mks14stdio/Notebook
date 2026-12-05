package ru.mks14.notebook.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.fake.FakeNoteRepository
import ru.mks14.notebook.fake.FakeShareManager
import ru.mks14.notebook.ui.screen.editor.NoteEditorViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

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
        val shareManager = FakeShareManager()

        val viewModel = NoteEditorViewModel(noteId, shareManager, repository, backgroundScope)
        advanceUntilIdle()

        assertEquals("Старый заголовок", viewModel.titleState.text.toString())
    }
}