package ru.mks14.notebook.ui.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material.RichText
import ru.mks14.notebook.domain.model.NoteColor


private fun NoteColor.toUIColor() = when (this) {
    NoteColor.None -> Color(0xFFA1AEB1)
    NoteColor.Amaranth -> Color(0xFFd1495b)
    NoteColor.BrightAmber -> Color(0xFFc874d9)
    NoteColor.VintageBerry -> Color(0xFF922D50)
}


@OptIn(ExperimentalRichTextApi::class)
@Composable
fun NoteCard(
    title: String,
    content: String,
    color: NoteColor,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    val richTextState = rememberRichTextState()

    LaunchedEffect(content) {
        richTextState.setHtml(content)
    }


    Card(
        modifier = modifier.fillMaxWidth().combinedClickable(
            onClick = onClick, onLongClick = onLongClick
        ),
        colors = CardDefaults.cardColors(
            containerColor = color.toUIColor(),
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            if (content.isNotBlank()) {
                RichText(
                    state = richTextState,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
