package ru.mks14.notebook.ui.screen.editor.toolbar

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.model.RichTextState
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.cd_tool_bold
import notebook.shared.generated.resources.cd_tool_color_picker
import notebook.shared.generated.resources.cd_tool_italic
import notebook.shared.generated.resources.cd_tool_list
import notebook.shared.generated.resources.cd_tool_numeric_list
import notebook.shared.generated.resources.ic_arrow_back
import notebook.shared.generated.resources.ic_format_bold
import notebook.shared.generated.resources.ic_format_italic
import notebook.shared.generated.resources.ic_format_list_bulleted
import notebook.shared.generated.resources.ic_format_list_numbered
import notebook.shared.generated.resources.ic_palette
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import ru.mks14.notebook.domain.model.NoteColor


@Composable
fun EditorToolBar(
    state: EditorToolbarState,
    content: RichTextState,
    onColorSelected: (NoteColor) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(state.mode, modifier = modifier) { mode ->
        when (mode) {
            ToolbarMode.Formatting -> FormattingRow(
                content = content,
                onPaletteClick = state::showColors
            )

            ToolbarMode.ColorPicker -> ColorPickerRow(
                selected = state.color,
                onSelect = onColorSelected,
                onBack = state::showFormatting
            )
        }
    }
}


@Composable
private fun FormattingRow(content: RichTextState, onPaletteClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ToolButton(
            onClick = { content.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold)) },
            painter = painterResource(Res.drawable.ic_format_bold),
            stringResource(Res.string.cd_tool_bold)
        )
        ToolButton(
            onClick = { content.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic)) },
            painter = painterResource(Res.drawable.ic_format_italic),
            stringResource(Res.string.cd_tool_italic)
        )
        ToolButton(
            onClick = { content.toggleUnorderedList() },
            painter = painterResource(Res.drawable.ic_format_list_bulleted),
            stringResource(Res.string.cd_tool_list)
        )
        ToolButton(
            onClick = { content.toggleOrderedList() },
            painter = painterResource(Res.drawable.ic_format_list_numbered),
            stringResource(Res.string.cd_tool_numeric_list)
        )
        Spacer(Modifier.weight(1.0f))
        ToolButton(
            onClick = onPaletteClick,
            painter = painterResource(Res.drawable.ic_palette),
            stringResource(Res.string.cd_tool_color_picker)
        )
    }
}


@Composable
private fun ColorPickerRow(
    selected: NoteColor,
    onSelect: (NoteColor) -> Unit,
    onBack: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolButton(onBack, painterResource(Res.drawable.ic_arrow_back), "Back")
        NoteColor.entries.forEach { color ->
            ColorDot(color, isSelected = color == selected, onClick = { onSelect(color) })
        }
    }
}

