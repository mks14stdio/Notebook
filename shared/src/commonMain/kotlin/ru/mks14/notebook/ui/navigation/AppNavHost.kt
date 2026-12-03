package ru.mks14.notebook.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ru.mks14.notebook.domain.model.NoteId
import ru.mks14.notebook.ui.screen.main.mainScreen
import ru.mks14.notebook.ui.screen.editor.noteEditor
import ru.mks14.notebook.ui.screen.search.searchScreen
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@OptIn(ExperimentalUuidApi::class)
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(navConfig, Home)
    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),

        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it })
        },

        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
        predictivePopTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },

        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            mainScreen(onSearch = {backStack.add(Search)}) {
                noteId ->
                val noteId: NoteId = noteId ?: NoteId(Uuid.generateV7().toString())
                backStack.add(NoteEditor(noteId))
            }
            noteEditor {
                backStack.removeLastOrNull()
            }

            searchScreen(onBack = {backStack.removeLastOrNull()}) {
                noteId ->
                backStack.add(NoteEditor(noteId))
            }
        }
    )
}

