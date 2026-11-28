package ru.mks14.notebook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.ic_arrow_back
import notebook.shared.generated.resources.ic_format_bold
import notebook.shared.generated.resources.ic_format_italic
import notebook.shared.generated.resources.ic_format_list_bulleted
import notebook.shared.generated.resources.ic_format_list_numbered
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.navigation.NoteEditor
import kotlin.uuid.Uuid

fun EntryProviderScope<NavKey>.noteEditor(onBack: () -> Unit) {
    entry<NoteEditor> { noteEditor ->

        val viewModel: NoteEditorViewModel = koinViewModel {
            parametersOf(noteEditor.noteId)
        }

        NoteEditorScreen(viewModel.titleState, viewModel.contentState) {
            onBack()
        }
    }
}


@Composable
private fun NoteEditorScreen(
    title: TextFieldState,
    content: RichTextState,
    onBack: () -> Unit,

    ) {

    val density = LocalDensity.current
    val keyboardHeightDp = with(density) {
        WindowInsets.ime.getBottom(density).toDp()
    }

    Scaffold(
        topBar = { TopBar(onBack) }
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

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolButton(
                        onClick = { content.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold)) },
                        painter = painterResource(Res.drawable.ic_format_bold),
                        "Bold"
                    )
                    ToolButton(
                        onClick = { content.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic)) },
                        painter = painterResource(Res.drawable.ic_format_italic),
                        "Italic"
                    )
                    ToolButton(
                        onClick = { content.toggleUnorderedList() },
                        painter = painterResource(Res.drawable.ic_format_list_bulleted),
                        "• List"
                    )
                    ToolButton(
                        onClick = { content.toggleOrderedList() },
                        painter = painterResource(Res.drawable.ic_format_list_numbered),
                        "1. List"
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolButton(
    onClick: () -> Unit,
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = "To back"
                )
            }
        },
        title = {

        }
    )
}

@Preview(showSystemUi = true)
@Composable
private fun NoteEditorPreview() {
    MaterialTheme {
        NoteEditorScreen(rememberTextFieldState(), rememberRichTextState(), {})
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
                        "Название...",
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
                            "Напишите что-нибуть...",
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