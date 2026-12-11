package ru.mks14.notebook.ui.screen.editor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.nodes.Node
import com.fleeksoft.ksoup.nodes.TextNode
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.trigger.Trigger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.domain.repository.HashTagRepository
import ru.mks14.notebook.domain.repository.NoteRepository
import ru.mks14.notebook.platform.ShareManager
import ru.mks14.notebook.ui.screen.editor.toolbar.EditorToolbarState
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private data class Draft(
    val title: String,
    val content: String,
    val color: NoteColor
)

@OptIn(ExperimentalRichTextApi::class, ExperimentalUuidApi::class)
class NoteEditorViewModel(
    private val noteId: NoteId,
    private val shareManager: ShareManager,
    private val noteRepository: NoteRepository,
    private val hashTagRepository: HashTagRepository,
    private val appScope: CoroutineScope
) : ViewModel() {

    val contentState = RichTextState()
    val titleState = TextFieldState()
    
    val toolbarState = EditorToolbarState()

    val hashTags: StateFlow<List<HashTag>> = hashTagRepository.observeHashTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private var currentNote: Note? = null
    private var isInitialized = false
    private val persistMutex = Mutex()

    init {
        contentState.registerTrigger(
            Trigger(
                id = "hashtag",
                char = '#',
                style = { SpanStyle(color = Color.Magenta) },
            )
        )


        viewModelScope.launch {
            val note = noteRepository.observerNote(noteId).first()
            if (note != null) {
                currentNote = note
                titleState.edit { replace(0, length, note.title) }
                toolbarState.selectColor(note.color)
                contentState.setHtml(note.content)
            }
            isInitialized = true
            startAutoSave()
        }
    }

    fun share() {
        val note = currentNote ?: return

        val stringBuilder = StringBuilder()
        stringBuilder.appendLine(note.title)
        stringBuilder.append(htmlToFormattedText(note.content))

        shareManager.send(stringBuilder.toString())
    }

    fun upsertHashTag(value: String): HashTag {
        val normalized = value.trim().removePrefix("#")
        val existing = hashTags.value.firstOrNull { it.value.equals(normalized, ignoreCase = true) }
        val hashTag = existing ?: HashTag(
            id = HashTagId(Uuid.generateV7().toString()),
            value = normalized
        )

        appScope.launch {
            if (existing == null) {
                hashTagRepository.upsert(hashTag)
            }
            hashTagRepository.upsertRef(noteId = noteId, hashTagId = hashTag.id)
        }
        return hashTag
    }

    private fun htmlToFormattedText(html: String): String {
        val doc = Ksoup.parse(html)
        doc.select("script, style, head").remove()

        return buildString {
            traverseNodes(doc.body(), this, indentLevel = 0)
        }
            .replace(Regex("[ \\t]+\\n"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun traverseNodes(node: Node, sb: StringBuilder, indentLevel: Int) {
        when (node) {
            is TextNode -> {
                val text = node.text().replace(Regex("\\s+"), " ")
                if (text.isNotBlank()) {
                    sb.append(text)
                }
            }
            is Element -> {
                val tag = node.normalName()
                val indent = "  ".repeat(indentLevel)

                when (tag) {
                    "br" -> sb.append("\n").append(indent)
                    "p", "div", "h1", "h2", "h3", "h4", "blockquote" -> {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append("\n")
                        sb.append(indent)
                        node.childNodes().forEach { traverseNodes(it, sb, indentLevel) }
                        sb.append("\n\n")
                    }
                    "ul" -> {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append("\n")
                        node.children().filter { it.normalName() == "li" }.forEach { li ->
                            sb.append(indent).append("• ")
                            li.childNodes().forEach { traverseNodes(it, sb, indentLevel + 1) }
                            if (!sb.endsWith("\n")) sb.append("\n")
                        }
                        if (indentLevel == 0) sb.append("\n")
                    }
                    "ol" -> {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append("\n")
                        node.children().filter { it.normalName() == "li" }.forEachIndexed { index, li ->
                            sb.append(indent).append("${index + 1}. ")
                            li.childNodes().forEach { traverseNodes(it, sb, indentLevel + 1) }
                            if (!sb.endsWith("\n")) sb.append("\n")
                        }
                        if (indentLevel == 0) sb.append("\n")
                    }
                    else -> {
                        node.childNodes().forEach { traverseNodes(it, sb, indentLevel) }
                    }
                }
            }
        }
    }


    @OptIn(FlowPreview::class)
    private fun startAutoSave() {
        viewModelScope.launch {
            combine(
                snapshotFlow { titleState.text.toString() },
                snapshotFlow { contentState.toHtml() },
                snapshotFlow { toolbarState.color }
            ) { title, content, color ->
                Draft(title, content, color)
            }
                .debounce(1000.milliseconds)
                .collect { draft ->
                    if (!isInitialized) return@collect
                    persist(draft)
                }
        }
    }

    private suspend fun persist(draft: Draft) = persistMutex.withLock {
        if (!isInitialized) return@withLock

        val isEmpty =
            draft.title.isBlank() && (draft.content.isBlank() || contentState.annotatedString.text.isBlank())

        if (isEmpty) {
            currentNote?.let {
                noteRepository.delete(it.id)
                currentNote = null
            }
        } else {
            val noteToSave = currentNote?.copy(
                title = draft.title,
                content = draft.content,
                color = draft.color,
                updatedAt = Clock.System.now()
            ) ?: Note.create(
                noteId = noteId,
                title = draft.title,
                content = draft.content,
                color = draft.color
            )

            noteRepository.upsert(noteToSave)
            currentNote = noteToSave
        }
    }

    override fun onCleared() {
        super.onCleared()
        val title = titleState.text.toString()
        val content = contentState.toHtml()
        val color = toolbarState.color
        appScope.launch {
            persist(
                Draft(
                    title = title,
                    content = content,
                    color = color
                )
            )
        }
    }
}