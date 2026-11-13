package by.overpas.notes.feature.add.note.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.notes.feature.add.note.FakeAddNoteAppDependencies
import by.overpas.notes.feature.add.note.FakeAddNoteNavigator
import by.overpas.notes.feature.add.note.FakeAddNoteRootDependencies
import by.overpas.notes.feature.add.note.FakeNotesDb
import by.overpas.notes.feature.add.note.di.AddNoteGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AddNoteUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val notesDb = FakeNotesDb()
    private val navigator = FakeAddNoteNavigator()
    private val graph = createGraphFactory<AddNoteGraph.Factory>()
        .create(
            dependencies = FakeAddNoteAppDependencies(notesDb = notesDb),
            rootDependencies = FakeAddNoteRootDependencies(addNoteNavigator = navigator),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun saveButtonIsDisabledWhenContentIsEmpty() =
        runUltronUiTest {
            with(AddNotePage) {
                setContent(component)

                assertSaveButtonIsDisabled()
            }
        }

    @Test
    fun saveButtonIsEnabledWhenContentIsTyped() =
        runUltronUiTest {
            with(AddNotePage) {
                setContent(component)

                typeContent("Call mum")

                assertSaveButtonIsEnabled()
            }
        }

    @Test
    fun typedNoteIsInsertedWhenSaveButtonClicked() =
        runUltronUiTest {
            with(AddNotePage) {
                setContent(component)

                typeContent("Call mum")
                clickSave()
                waitUntil { notesDb.insertedContents.isNotEmpty() }

                assertEquals(listOf("Call mum"), notesDb.insertedContents)
            }
        }

    @Test
    fun sheetIsClosedWhenNoteIsSaved() =
        runUltronUiTest {
            with(AddNotePage) {
                setContent(component)

                typeContent("Call mum")
                clickSave()
                waitUntil { navigator.isCloseCalled }

                assertTrue(navigator.isCloseCalled)
            }
        }
}
