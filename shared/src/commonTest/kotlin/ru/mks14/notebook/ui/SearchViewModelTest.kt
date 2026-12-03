package ru.mks14.notebook.ui

import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.fake.FakeNoteRepository
import ru.mks14.notebook.ui.screen.search.SearchViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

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
        Snapshot.sendApplyNotifications()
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
        Snapshot.sendApplyNotifications()
        advanceTimeBy(350.milliseconds)
        advanceUntilIdle()

        val results = viewModel.foundedNotes.value
        assertTrue(results.isEmpty())
    }

    @Test
    fun `search ignores HTML tags in content`() = runTest {
        val note = Note.create("Заметка", "<strong>Hello World</strong>", NoteId("1"))
        val repository = FakeNoteRepository(listOf(note))

        val viewModel = SearchViewModel(repository)
        backgroundScope.launch { viewModel.foundedNotes.collect() }
        advanceUntilIdle()

        // Поиск по названию HTML-тега "strong" не должен возвращать заметку
        viewModel.searchState.edit { replace(0, length, "strong") }
        Snapshot.sendApplyNotifications()
        advanceTimeBy(350.milliseconds)
        advanceUntilIdle()

        assertTrue(viewModel.foundedNotes.value.isEmpty())

        // Поиск по-видимому тексту "Hello" должен находить заметку
        viewModel.searchState.edit { replace(0, length, "Hello") }
        Snapshot.sendApplyNotifications()
        advanceTimeBy(350.milliseconds)
        advanceUntilIdle()

        assertEquals(1, viewModel.foundedNotes.value.size)
        assertEquals("Заметка", viewModel.foundedNotes.value[0].title)
    }
}