package ru.mks14.notebook.ui.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.screen.main.MainScreenViewModel
import ru.mks14.notebook.ui.screen.editor.NoteEditorViewModel
import ru.mks14.notebook.ui.screen.search.SearchViewModel


val vmModule = module {
    viewModel {
        MainScreenViewModel(get(), get(), get())
    }

    single<CoroutineScope>(named("appScope")) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    viewModel {
        SearchViewModel(get())
    }

    viewModel {
        (noteId: NoteId) ->
        NoteEditorViewModel(
            noteId = noteId,
            noteRepository = get(),
            hashTagRepository = get(),
            shareManager = get(),
            appScope = get(named("appScope")),
            formatters = get()
        )
    }
}