package ru.mks14.notebook.ui.share.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.ic_keep
import org.jetbrains.compose.resources.painterResource
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.ui.share.toUIColor


@OptIn(ExperimentalRichTextApi::class, ExperimentalLayoutApi::class)
@Composable
fun NoteCard(
    title: String,
    content: String,
    color: NoteColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hashTag: List<HashTag> = emptyList(),
    isPinned: Boolean = false,
    onLongClick: () -> Unit = {}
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
            Row {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
                if (isPinned)
                    Icon(painter = painterResource(Res.drawable.ic_keep),
                        tint = Color.Black,
                        contentDescription = null)
            }
            if (content.isNotBlank()) {
                RichText(
                    state = richTextState,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hashTag.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hashTag.forEach { tag ->
                        Surface(
                            color = Color.Black.copy(alpha = 0.08f),
                            contentColor = Color.Black.copy(alpha = 0.85f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "#${tag.value}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

        }
    }
}
