package ru.mks14.notebook.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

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
            Note(NoteId("1"), "Заголовок", "Текст", NoteColor.None, now, now - 1.seconds)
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