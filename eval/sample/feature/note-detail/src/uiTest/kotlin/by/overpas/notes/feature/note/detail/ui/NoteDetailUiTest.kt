package by.overpas.notes.feature.note.detail.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.detail.FakeNoteDetailAppDependencies
import by.overpas.notes.feature.note.detail.FakeNoteDetailNavigator
import by.overpas.notes.feature.note.detail.FakeNoteDetailRootDependencies
import by.overpas.notes.feature.note.detail.FakeNotesDb
import by.overpas.notes.feature.note.detail.di.NoteDetailGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NoteDetailUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val notesDb = FakeNotesDb(listOf(Note(id = 1L, content = "Draft")))
    private val navigator = FakeNoteDetailNavigator()
    private val graph = createGraphFactory<NoteDetailGraph.Factory>()
        .create(
            dependencies = FakeNoteDetailAppDependencies(notesDb = notesDb),
            rootDependencies = FakeNoteDetailRootDependencies(noteDetailNavigator = navigator),
        )
    private val component = graph.componentFactory.create(componentContext, 1L)

    @Test
    fun storedContentIsDisplayed() =
        runUltronUiTest {
            with(NoteDetailPage) {
                setContent(component)

                assertContentEquals("Draft")
            }
        }

    @Test
    fun replacedContentIsSaved() =
        runUltronUiTest {
            with(NoteDetailPage) {
                setContent(component)

                replaceContent("Final")
                waitUntil { notesDb.notes.single().content == "Final" }

                assertEquals(listOf(Note(id = 1L, content = "Final")), notesDb.notes)
            }
        }

    @Test
    fun backButtonClickNavigatesBack() =
        runUltronUiTest {
            with(NoteDetailPage) {
                setContent(component)

                clickBack()
                awaitIdle()

                assertTrue(navigator.isNavigateBackCalled)
            }
        }
}
