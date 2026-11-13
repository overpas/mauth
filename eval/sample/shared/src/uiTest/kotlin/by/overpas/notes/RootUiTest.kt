package by.overpas.notes

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.add.note.ui.AddNotePage
import by.overpas.notes.feature.note.detail.ui.NoteDetailPage
import by.overpas.notes.feature.note.list.ui.NoteListPage
import by.overpas.notes.ui.RootPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RootUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )

    @Test
    fun storedNoteIsListed() =
        runUltronUiTest {
            val component = createGraphFactory<TestAppGraph.Factory>()
                .create(FakeNotesDb(listOf(Note(id = 1L, content = "Buy milk"))))
                .rootEntryPointFactory
                .create(componentContext)
                .rootComponent
            with(RootPage) {
                setContent(component)
            }

            NoteListPage.assertNoteTextEquals(index = 0, text = "Buy milk")
        }

    @Test
    fun noteAddedFromSheetIsListed() =
        runUltronUiTest {
            val component = createGraphFactory<TestAppGraph.Factory>()
                .create(FakeNotesDb())
                .rootEntryPointFactory
                .create(componentContext)
                .rootComponent
            with(RootPage) {
                setContent(component)
            }

            NoteListPage.clickAddButton()
            AddNotePage.typeContent("Call mum")
            AddNotePage.clickSave()

            NoteListPage.assertNoteTextEquals(index = 0, text = "Call mum")
        }

    @Test
    fun editedNoteIsListed() =
        runUltronUiTest {
            val component = createGraphFactory<TestAppGraph.Factory>()
                .create(FakeNotesDb(listOf(Note(id = 1L, content = "Draft"))))
                .rootEntryPointFactory
                .create(componentContext)
                .rootComponent
            with(RootPage) {
                setContent(component)
            }

            NoteListPage.clickNote(index = 0)
            NoteDetailPage.replaceContent("Final")
            NoteDetailPage.clickBack()

            NoteListPage.assertNoteTextEquals(index = 0, text = "Final")
        }
}
