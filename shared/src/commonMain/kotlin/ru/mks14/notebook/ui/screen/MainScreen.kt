package ru.mks14.notebook.ui.screen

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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.create_new_note
import notebook.shared.generated.resources.ic_add
import notebook.shared.generated.resources.ic_search
import notebook.shared.generated.resources.user_notes
import notebook.shared.generated.resources.user_notes_count
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.mks14.notebook.domain.model.Note
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.components.NoteCard
import ru.mks14.notebook.ui.navigation.Home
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
                MainScreenContent(currentState.notes, snackbarHostState, onSearch, {n -> viewModel.setCurrentNote(n)},onNoteClick)
                currentNote?.let { note ->
                    ModalBottomSheet(onDismissRequest = { viewModel.setCurrentNote(null) }) {
                        NoteBottomSheet(note, {
                            viewModel.deleteNote()
                        })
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
            Text("Удалить заметку")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun NoteBottomSheetPreview() {
    val note = Note.create(
        title = "Hello World",
        content = "Content",
        noteId = NoteId("1234-1234-1234-1234")
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    MaterialTheme {
        ModalBottomSheet(
            onDismissRequest = {},
            sheetState = sheetState
        ) {
            NoteBottomSheet(
                note = note,
                onDelete = {}
            )
        }
    }
}

@Composable
private fun MainScreenContent(
    notes: List<Note>,
    snackbarHostState : SnackbarHostState,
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
        repeat(10) {
            add(
                Note(
                    id = NoteId(it.toString()),
                    title = "Заметка №$it",
                    content = "Это пример содержимого заметки.",
                    createdAt = Clock.System.now(),
                    updatedAt = Clock.System.now()
                )
            )
        }
    }

    MaterialTheme {
        MainScreenContent(notes, SnackbarHostState(), {}, {}) {}
    }
}