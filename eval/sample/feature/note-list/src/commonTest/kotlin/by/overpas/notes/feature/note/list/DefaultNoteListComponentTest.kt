package by.overpas.notes.feature.note.list

import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.list.di.NoteListGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultNoteListComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val navigator = FakeNoteListNavigator()
    private val graph = createGraphFactory<NoteListGraph.Factory>()
        .create(
            dependencies = FakeNoteListAppDependencies(
                mainDispatcher = testDispatcher,
                notesDb = FakeNotesDb(listOf(Note(id = 1L, content = "Buy milk"))),
            ),
            rootDependencies = FakeNoteListRootDependencies(
                noteListNavigator = navigator,
            ),
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains the stored notes`() =
        runTest(testDispatcher) {
            val expected = NoteListState(listOf(NoteItem(id = 1L, content = "Buy milk")))
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `onNoteClick navigates to the clicked note`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.onNoteClick(1L)
            advanceUntilIdle()

            assertEquals(1L, navigator.openedNoteId)
        }

    @Test
    fun `onAddClick navigates to add note`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.onAddClick()
            advanceUntilIdle()

            assertTrue(navigator.isNavigateToAddNoteCalled)
        }
}
