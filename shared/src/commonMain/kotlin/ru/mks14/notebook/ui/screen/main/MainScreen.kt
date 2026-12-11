package ru.mks14.notebook.ui.screen.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.bt_delete_note
import notebook.shared.generated.resources.bt_pin_note
import notebook.shared.generated.resources.bt_unpin_note
import notebook.shared.generated.resources.create_new_note
import notebook.shared.generated.resources.ic_add
import notebook.shared.generated.resources.ic_search
import notebook.shared.generated.resources.user_notes
import notebook.shared.generated.resources.user_notes_count
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.mks14.notebook.domain.model.HashTag
import ru.mks14.notebook.domain.model.HashTagId
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteColor
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.navigation.Home
import ru.mks14.notebook.ui.share.components.NoteCard
import ru.mks14.notebook.ui.theme.NotebookTheme
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
fun EntryProviderScope<NavKey>.mainScreen(onSearch: () -> Unit, onNoteClick: (NoteId?) -> Unit) {
    entry<Home> {
        val viewModel: MainScreenViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        val currentNote by viewModel.currentNote.collectAsStateWithLifecycle()
        val snackbarHostState = viewModel.snackbarHostState


        when (val currentState = state) {
            is MainScreenState.Loading -> {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            is MainScreenState.Loaded -> {
                MainScreenContent(
                    currentState.notes,
                    snackbarHostState,
                    onSearch,
                    { n -> viewModel.setCurrentNote(n) },
                    onNoteClick
                )
                currentNote?.let { note ->
                    ModalBottomSheet(onDismissRequest = { viewModel.setCurrentNote(null) }) {
                        NoteBottomSheet(note, {
                            viewModel.deleteNote()
                        }, viewModel::togglePin)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteBottomSheet(
    note: Note,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = note.id.value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onDelete,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.bt_delete_note))
        }
        Button(
            onClick = onPin,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (note.pinned) Text(stringResource(Res.string.bt_unpin_note), color = MaterialTheme.colorScheme.onPrimaryContainer)
            else Text(stringResource(Res.string.bt_pin_note), color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun NoteBottomSheetPreview() {
    val note = Note.create(
        title = "Hello World",
        content = "Content",
        noteId = NoteId("1234-1234-1234-1234")
    )


    NotebookTheme {
        NoteBottomSheet(
            note = note,
            onDelete = {},
            onPin = {}
        )
    }
}

@Composable
private fun MainScreenContent(
    notes: List<Note>,
    snackbarHostState: SnackbarHostState,
    onSearch: () -> Unit,
    onLongNoteClick: (Note) -> Unit,
    onNoteClick: (NoteId?) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopBar(notes.size, onSearch)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNoteClick(null) }
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_add),
                    tint = MaterialTheme.colorScheme.surfaceTint,
                    contentDescription = stringResource(Res.string.create_new_note)
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes, key = { item -> item.id.value }) { item ->
                    NoteCard(
                        title = item.title,
                        content = item.content,
                        hashTag = item.hashtags,
                        isPinned = item.pinned,
                        color = item.color,
                        onClick = { onNoteClick(item.id) },
                        onLongClick = { onLongNoteClick(item) }
                    )
                }
            }
        }
    }
}


@Composable
private fun TopBar(count: Int, onSearch: () -> Unit) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = stringResource(Res.string.user_notes),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(Res.string.user_notes_count, count),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        },
        actions = {
            IconButton(onSearch) {
                Icon(
                    painter = painterResource(Res.drawable.ic_search),
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.surfaceTint
                )
            }

        }

    )
}

@Preview(showSystemUi = true)
@Composable
fun MainScreenPreview() {
    val notes: List<Note> = buildList {
        add(
            Note(
                id = NoteId("tagged"),
                title = "Заметка с тегами",
                color = NoteColor.Saffron,
                content = "Это пример содержимого заметки.",
                createdAt = Clock.System.now(),
                hashtags = listOf(
                    HashTag(HashTagId("1"), "Hello World"),
                    HashTag(HashTagId("2"), "Hello"),
                    HashTag(HashTagId("3"), "123"),
                    HashTag(HashTagId("4"), "work"),
                ),
                updatedAt = Clock.System.now()
            )
        )
        repeat(10) {
            add(
                Note(
                    id = NoteId(it.toString()),
                    title = "Заметка №$it",
                    color = NoteColor.entries[it % NoteColor.entries.size],
                    content = "Это пример содержимого заметки.",
                    createdAt = Clock.System.now(),
                    updatedAt = Clock.System.now()
                )
            )
        }
    }

    NotebookTheme {
        MainScreenContent(notes, SnackbarHostState(), {}, {}) {}
    }
}