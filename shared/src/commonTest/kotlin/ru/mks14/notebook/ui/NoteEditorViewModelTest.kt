package ru.mks14.notebook.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.fake.FakeNoteRepository
import ru.mks14.notebook.ui.screen.editor.NoteEditorViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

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