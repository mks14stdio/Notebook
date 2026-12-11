package ru.mks14.notebook.ui.screen.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.clear
import notebook.shared.generated.resources.ic_close
import notebook.shared.generated.resources.notes_found
import notebook.shared.generated.resources.search
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.share.components.NoteCard
import ru.mks14.notebook.ui.share.components.TopBarWithClose
import ru.mks14.notebook.ui.navigation.Search
import kotlin.time.Clock


fun EntryProviderScope<NavKey>.searchScreen(onBack: () -> Unit, goToEdit: (NoteId) -> Unit) {
    entry<Search> {
        val viewModel: SearchViewModel = koinViewModel()
        val founded by viewModel.foundedNotes.collectAsStateWithLifecycle()
        SearchScreen(
            searchFieldState = viewModel.searchState,
            founded = founded,
            onClose = onBack,
            onNoteClick = goToEdit
        )
    }

}


@Composable
private fun SearchScreen(
    searchFieldState: TextFieldState,
    founded: List<Note>,
    onClose: () -> Unit,
    onNoteClick: (NoteId) -> Unit,
) {
    Scaffold(topBar = { TopBarWithClose(onClose) }) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    state = searchFieldState,
                    placeholder = { Text(stringResource(Res.string.search)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    trailingIcon = {
                        if (searchFieldState.text.isNotEmpty()) {
                            IconButton(onClick = { searchFieldState.clearText() }) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_close),
                                    contentDescription = stringResource(Res.string.clear)
                                )
                            }
                        }
                    }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (founded.isNotEmpty()) {
                        item(key = "header") {
                            Text(
                                text = stringResource(Res.string.notes_found),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }

                    items(
                        items = founded,
                        key = { note -> note.id.value }
                    ) { note ->
                        NoteCard(
                            title = note.title,
                            isPinned = note.pinned,
                            content = note.content,
                            hashTag = note.hashtags,
                            color = note.color,
                            onClick = { onNoteClick(note.id) },
                        )
                    }
                }
            }
        }
    }
}


@Preview(showSystemUi = true)
@Composable
private fun SearchScreenPreview() {
    val state = rememberTextFieldState()
    val notes = remember {
        buildList {
            repeat(10) {
                add(
                    Note(
                        NoteId("$it"),
                        "$it. Note",
                        "Content",
                        NoteColor.None,
                        Clock.System.now(),
                        Clock.System.now()
                    )
                )
            }
        }
    }

    val founded by remember(state, notes) {
        derivedStateOf {
            val query = state.text.toString()
            if (query.isBlank()) notes
            else notes.filter { it.title.contains(query, ignoreCase = true) }
        }
    }

    MaterialTheme {
        SearchScreen(state, founded, {}) {}
    }
}