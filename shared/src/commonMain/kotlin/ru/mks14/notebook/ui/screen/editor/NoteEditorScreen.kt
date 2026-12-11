package ru.mks14.notebook.ui.screen.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.RichSpanStyle
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.TriggerSuggestions
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.cd_share
import notebook.shared.generated.resources.ic_share
import notebook.shared.generated.resources.note_content
import notebook.shared.generated.resources.note_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.ui.navigation.NoteEditor
import ru.mks14.notebook.ui.screen.editor.toolbar.EditorToolBar
import ru.mks14.notebook.ui.screen.editor.toolbar.EditorToolbarState
import ru.mks14.notebook.ui.screen.editor.toolbar.rememberEditorToolbarState
import ru.mks14.notebook.ui.share.components.TopBarWithClose

private sealed interface HashTagSuggestion {
    data class Existing(val tag: HashTag) : HashTagSuggestion
    data class Create(val value: String) : HashTagSuggestion
}

fun EntryProviderScope<NavKey>.noteEditor(onBack: () -> Unit) {
    entry<NoteEditor> { noteEditor ->

        val viewModel: NoteEditorViewModel = koinViewModel {
            parametersOf(noteEditor.noteId)
        }
        val hashTags by viewModel.hashTags.collectAsStateWithLifecycle()

        NoteEditorScreen(
            title = viewModel.titleState,
            content = viewModel.contentState,
            toolbarState = viewModel.toolbarState,
            hashTags = hashTags,
            onCreateHashTag = viewModel::upsertHashTag,
            onShare = viewModel::share,
            onColorSelected = viewModel.toolbarState::selectColor,
            onBack = onBack
        )
    }
}


@Composable
private fun NoteEditorScreen(
    title: TextFieldState,
    content: RichTextState,
    toolbarState: EditorToolbarState,
    hashTags: List<HashTag>,
    onCreateHashTag: (String) -> HashTag,
    onShare: () -> Unit,
    onColorSelected: (NoteColor) -> Unit,
    onBack: () -> Unit,
) {

    val density = LocalDensity.current
    val keyboardHeightDp = with(density) {
        WindowInsets.ime.getBottom(density).toDp()
    }

    Scaffold(
        topBar = {
            TopBarWithClose(onBack, actions = {
                IconButton(onClick = onShare) {
                    Icon(painter = painterResource(Res.drawable.ic_share),
                        contentDescription = stringResource(Res.string.cd_share))
                }
            })
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding).padding(bottom = keyboardHeightDp)) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoteRichEditor(
                    title = title,
                    content = content,
                    hashTags = hashTags,
                    onCreateHashTag = onCreateHashTag,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )

                HorizontalDivider()
                EditorToolBar(
                    state = toolbarState,
                    content = content,
                    onColorSelected = onColorSelected,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}


@Preview(showSystemUi = true)
@Composable
private fun NoteEditorPreview() {
    MaterialTheme {
        NoteEditorScreen(
            title = rememberTextFieldState(),
            content = rememberRichTextState(),
            toolbarState = rememberEditorToolbarState(),
            hashTags = emptyList(),
            onCreateHashTag = { HashTag(id = ru.mks14.notebook.domain.model.HashTagId("preview"), value = it) },
            onShare = {},
            onColorSelected = {},
            onBack = {}
        )
    }
}


@OptIn(ExperimentalRichTextApi::class)
@Composable
private fun NoteRichEditor(
    title: TextFieldState,
    hashTags: List<HashTag>,
    content: RichTextState,
    onCreateHashTag: (String) -> HashTag,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        BasicTextField(
            state = title,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            enabled = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            decorator = { innerTextField ->
                if (title.text.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.note_title),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                innerTextField()
            },
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            BasicRichTextEditor(
                state = content,
                modifier = Modifier.fillMaxSize(),
                enabled = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                readOnly = false,
                singleLine = false,
                decorationBox = { innerTextField ->
                    Box {
                        if (content.annotatedString.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.note_content),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                        innerTextField()
                    }
                }
            )

            TriggerSuggestions(
                state = content,
                triggerId = "hashtag",
                suggestions = { query ->
                    val normalized = query.trim().removePrefix("#")
                    val matches = hashTags.filter { it.value.contains(normalized, ignoreCase = true) }
                        .map<HashTag, HashTagSuggestion> { HashTagSuggestion.Existing(it) }

                    val canCreate = normalized.isNotBlank() &&
                        hashTags.none { it.value.equals(normalized, ignoreCase = true) }
                    if (canCreate) matches + HashTagSuggestion.Create(normalized) else matches
                },
                onSelect = { suggestion ->
                    val tag = when (suggestion) {
                        is HashTagSuggestion.Existing -> onCreateHashTag(suggestion.tag.value)
                        is HashTagSuggestion.Create -> onCreateHashTag(suggestion.value)
                    }
                    RichSpanStyle.Token(
                        triggerId = "hashtag",
                        id = tag.id.value,
                        label = "#${tag.value}",
                    )
                },
                item = { suggestion ->
                    when (suggestion) {
                        is HashTagSuggestion.Existing -> Text("#${suggestion.tag.value}")
                        is HashTagSuggestion.Create -> {
                            Column {
                                Text("Создать #${suggestion.value}", fontWeight = FontWeight.Medium)
                                Text("Новый хэштег", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                },
            )
        }
    }
}