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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.cd_share
import notebook.shared.generated.resources.ic_share
import notebook.shared.generated.resources.note_content
import notebook.shared.generated.resources.note_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.ui.navigation.NoteEditor
import ru.mks14.notebook.ui.screen.editor.toolbar.EditorToolBar
import ru.mks14.notebook.ui.screen.editor.toolbar.EditorToolbarState
import ru.mks14.notebook.ui.screen.editor.toolbar.rememberEditorToolbarState
import ru.mks14.notebook.ui.share.components.TopBarWithClose

fun EntryProviderScope<NavKey>.noteEditor(onBack: () -> Unit) {
    entry<NoteEditor> { noteEditor ->

        val viewModel: NoteEditorViewModel = koinViewModel {
            parametersOf(noteEditor.noteId)
        }

        NoteEditorScreen(
            title = viewModel.titleState,
            content = viewModel.contentState,
            toolbarState = viewModel.toolbarState,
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
            rememberTextFieldState(),
            rememberRichTextState(),
            rememberEditorToolbarState(),
            {},
            {}, {})
    }
}


@Composable
private fun NoteRichEditor(
    title: TextFieldState,
    content: RichTextState,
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
        BasicRichTextEditor(
            state = content,
            modifier = Modifier.weight(1.0f).fillMaxWidth(),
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
    }
}