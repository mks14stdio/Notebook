package ru.mks14.notebook.ui

import androidx.compose.runtime.snapshots.Snapshot
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ru.mks14.notebook.data.di.ContentFormatFactoryImpl
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.fake.FakeHashTagRepository
import ru.mks14.notebook.fake.FakeNoteRepository
import ru.mks14.notebook.fake.FakeShareManager
import ru.mks14.notebook.ui.screen.editor.NoteEditorViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalRichTextApi::class)
class NoteEditorViewModelTest {

    private val noteId = NoteId("note-1")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads existing note title content and color into editor state`() = runTest {
        val note = Note.create(
            title = "Старый заголовок",
            content = "<p>Старый контент</p>",
            noteId = noteId,
            color = NoteColor.Saffron
        )
        val viewModel = createViewModel(noteRepository = FakeNoteRepository(listOf(note)))
        advanceUntilIdle()

        assertEquals("Старый заголовок", viewModel.titleState.text.toString())
        assertEquals("Старый контент", viewModel.contentState.annotatedString.text)
        assertEquals(NoteColor.Saffron, viewModel.toolbarState.color)
    }

    @Test
    fun `new note starts with empty editor state`() = runTest {
        val viewModel = createViewModel(noteRepository = FakeNoteRepository())
        advanceUntilIdle()

        assertEquals("", viewModel.titleState.text.toString())
        assertTrue(viewModel.contentState.annotatedString.text.isEmpty())
        assertEquals(NoteColor.None, viewModel.toolbarState.color)
    }

    @Test
    fun `hashTags exposes tags from repository`() = runTest {
        val tags = listOf(
            HashTag(HashTagId("tag-1"), "kotlin"),
            HashTag(HashTagId("tag-2"), "compose")
        )
        val viewModel = createViewModel(
            hashTagRepository = FakeHashTagRepository(tags),
            noteRepository = FakeNoteRepository()
        )
        backgroundScope.launch { viewModel.hashTags.collect() }
        advanceUntilIdle()

        assertEquals(tags, viewModel.hashTags.value)
    }

    @Test
    fun `share does nothing when note was not loaded`() = runTest {
        val shareManager = FakeShareManager()
        val viewModel = createViewModel(
            noteRepository = FakeNoteRepository(),
            shareManager = shareManager
        )
        advanceUntilIdle()

        viewModel.share()

        assertFalse(shareManager.done)
        assertNull(shareManager.lastData)
    }

    @Test
    fun `share sends title followed by plain text content`() = runTest {
        val note = Note.create(
            title = "Заголовок",
            content = "<p>Привет <strong>мир</strong></p>",
            noteId = noteId
        )
        val shareManager = FakeShareManager()
        val viewModel = createViewModel(
            noteRepository = FakeNoteRepository(listOf(note)),
            shareManager = shareManager
        )
        advanceUntilIdle()

        viewModel.share()

        assertTrue(shareManager.done)
        assertEquals("Заголовок\nПривет мир", shareManager.lastData)
    }

    @Test
    fun `share converts unordered and ordered lists to text lines`() = runTest {
        val note = Note.create(
            title = "Списки",
            content = "<ul><li>Первый</li><li>Второй</li></ul><ol><li>Один</li><li>Два</li></ol>",
            noteId = noteId
        )
        val shareManager = FakeShareManager()
        val viewModel = createViewModel(
            noteRepository = FakeNoteRepository(listOf(note)),
            shareManager = shareManager
        )
        advanceUntilIdle()

        viewModel.share()

        val data = assertNotNull(shareManager.lastData)
        assertTrue(data.contains("• Первый"))
        assertTrue(data.contains("• Второй"))
        assertTrue(data.contains("1. Один"))
        assertTrue(data.contains("2. Два"))
    }

    @Test
    fun `share strips script and style blocks from content`() = runTest {
        val note = Note.create(
            title = "Заголовок",
            content = "<style>.x { color: red }</style><script>alert('x')</script><p>Текст</p>",
            noteId = noteId
        )
        val shareManager = FakeShareManager()
        val viewModel = createViewModel(
            noteRepository = FakeNoteRepository(listOf(note)),
            shareManager = shareManager
        )
        advanceUntilIdle()

        viewModel.share()

        assertEquals("Заголовок\nТекст", shareManager.lastData)
    }

    @Test
    fun `upsertHashTag normalizes value and persists tag with reference`() = runTest {
        val hashTagRepository = FakeHashTagRepository()
        val viewModel = createViewModel(
            hashTagRepository = hashTagRepository,
            noteRepository = FakeNoteRepository()
        )
        advanceUntilIdle()

        val tag = viewModel.upsertHashTag("  #Новый ")
        runCurrent()

        assertEquals("Новый", tag.value)
        assertEquals(listOf(tag), hashTagRepository.upsertedHashTags)
        assertEquals(listOf(noteId to tag.id), hashTagRepository.upsertedRefs)
    }

    @Test
    fun `upsertHashTag reuses existing tag ignoring case`() = runTest {
        val existing = HashTag(HashTagId("tag-1"), "kotlin")
        val hashTagRepository = FakeHashTagRepository(listOf(existing))
        val viewModel = createViewModel(
            hashTagRepository = hashTagRepository,
            noteRepository = FakeNoteRepository()
        )
        backgroundScope.launch { viewModel.hashTags.collect() }
        advanceUntilIdle()

        val tag = viewModel.upsertHashTag("KOTLIN")
        runCurrent()

        assertEquals(existing, tag)
        assertTrue(hashTagRepository.upsertedHashTags.isEmpty())
        assertEquals(listOf(noteId to existing.id), hashTagRepository.upsertedRefs)
    }

    @Test
    fun `autosave persists edited title after debounce`() = runTest {
        val note = Note.create("Исходный заголовок", "<p>Контент</p>", noteId)
        val repository = FakeNoteRepository(listOf(note))
        val viewModel = createViewModel(noteRepository = repository)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "Новый заголовок") }
        flushDebounce()

        assertEquals("Новый заголовок", repository.observerNote(noteId).first()?.title)
    }

    @Test
    fun `autosave does not persist before debounce elapses`() = runTest {
        val note = Note.create("Исходный заголовок", "<p>Контент</p>", noteId)
        val repository = FakeNoteRepository(listOf(note))
        val viewModel = createViewModel(noteRepository = repository)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "Черновик") }
        Snapshot.sendApplyNotifications()
        advanceTimeBy(500.milliseconds)

        assertEquals("Исходный заголовок", repository.observerNote(noteId).first()?.title)
    }

    @Test
    fun `autosave creates note when draft content is added`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = createViewModel(noteRepository = repository)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "Новая заметка") }
        viewModel.contentState.setHtml("<p>Текст заметки</p>")
        flushDebounce()

        val saved = assertNotNull(repository.observerNote(noteId).first())
        assertEquals("Новая заметка", saved.title)
        assertTrue(saved.content.contains("Текст заметки"))
    }

    @Test
    fun `autosave persists selected color`() = runTest {
        val note = Note.create("Заметка", "<p>Текст</p>", noteId)
        val repository = FakeNoteRepository(listOf(note))
        val viewModel = createViewModel(noteRepository = repository)
        advanceUntilIdle()

        viewModel.toolbarState.selectColor(NoteColor.DustyRose)
        flushDebounce()

        assertEquals(NoteColor.DustyRose, repository.observerNote(noteId).first()?.color)
    }

    @Test
    fun `autosave deletes note when title and content become blank`() = runTest {
        val note = Note.create("Заголовок", "<p>Контент</p>", noteId)
        val repository = FakeNoteRepository(listOf(note))
        val viewModel = createViewModel(noteRepository = repository)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "") }
        viewModel.contentState.setHtml("")
        flushDebounce()

        assertNull(repository.observerNote(noteId).first())
    }

    @Test
    fun `autosave keeps note when only title is cleared`() = runTest {
        val note = Note.create("Заголовок", "<p>Контент</p>", noteId)
        val repository = FakeNoteRepository(listOf(note))
        val viewModel = createViewModel(noteRepository = repository)
        advanceUntilIdle()

        viewModel.titleState.edit { replace(0, length, "") }
        flushDebounce()

        val saved = assertNotNull(repository.observerNote(noteId).first())
        assertEquals("", saved.title)
        assertTrue(saved.content.contains("Контент"))
    }

    private fun TestScope.createViewModel(
        noteRepository: FakeNoteRepository,
        hashTagRepository: FakeHashTagRepository = FakeHashTagRepository(),
        shareManager: FakeShareManager = FakeShareManager(),
    ): NoteEditorViewModel = NoteEditorViewModel(
        noteId = noteId,
        shareManager = shareManager,
        noteRepository = noteRepository,
        formatters = ContentFormatFactoryImpl(),
        hashTagRepository = hashTagRepository,
        appScope = backgroundScope
    )

    private fun TestScope.flushDebounce() {
        Snapshot.sendApplyNotifications()
        advanceTimeBy(1100.milliseconds)
        advanceUntilIdle()
    }
}
