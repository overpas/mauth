package by.overpas.notes.feature.note.list.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.list.FakeNoteListAppDependencies
import by.overpas.notes.feature.note.list.FakeNoteListNavigator
import by.overpas.notes.feature.note.list.FakeNoteListRootDependencies
import by.overpas.notes.feature.note.list.FakeNotesDb
import by.overpas.notes.feature.note.list.di.NoteListGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NoteListUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val navigator = FakeNoteListNavigator()
    private val graph = createGraphFactory<NoteListGraph.Factory>()
        .create(
            dependencies = FakeNoteListAppDependencies(
                notesDb = FakeNotesDb(
                    listOf(
                        Note(id = 2L, content = "Call mum"),
                        Note(id = 1L, content = "Buy milk"),
                    ),
                ),
            ),
            rootDependencies = FakeNoteListRootDependencies(
                noteListNavigator = navigator,
            ),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun storedNotesAreListedNewestFirst() =
        runUltronUiTest {
            with(NoteListPage) {
                setContent(component)

                assertNoteTextEquals(index = 1, text = "Buy milk")
            }
        }

    @Test
    fun noteClickNavigatesToNoteDetail() =
        runUltronUiTest {
            with(NoteListPage) {
                setContent(component)

                clickNote(index = 0)
                awaitIdle()

                assertEquals(2L, navigator.openedNoteId)
            }
        }

    @Test
    fun addButtonClickNavigatesToAddNote() =
        runUltronUiTest {
            with(NoteListPage) {
                setContent(component)

                clickAddButton()
                awaitIdle()

                assertTrue(navigator.isNavigateToAddNoteCalled)
            }
        }
}
