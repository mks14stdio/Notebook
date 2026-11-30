package ru.mks14.notebook.ui.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.screen.MainScreenViewModel
import ru.mks14.notebook.ui.screen.NoteEditorViewModel
import ru.mks14.notebook.ui.screen.SearchViewModel


val vmModule = module {
    viewModel {
        MainScreenViewModel(get())
    }

    single<CoroutineScope>(named("appScope")) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    viewModel {
        SearchViewModel(get())
    }

    viewModel {
        (noteId: NoteId) ->
        NoteEditorViewModel(noteId = noteId, noteRepository = get(), appScope = get(named("appScope")))
    }
}