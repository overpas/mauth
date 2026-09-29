package by.overpas.notes.feature.note.detail

import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.detail.di.NoteDetailGraph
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
class DefaultNoteDetailComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val navigator = FakeNoteDetailNavigator()
    private val graph = createGraphFactory<NoteDetailGraph.Factory>()
        .create(
            dependencies = FakeNoteDetailAppDependencies(
                mainDispatcher = testDispatcher,
                notesDb = FakeNotesDb(listOf(Note(id = 1L, content = "Draft"))),
            ),
            rootDependencies = FakeNoteDetailRootDependencies(noteDetailNavigator = navigator),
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
    fun `state contains the stored content`() =
        runTest(testDispatcher) {
            val expected = NoteDetailState(content = "Draft")
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
                1L,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `onBackClick navigates back`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
                1L,
            )
            runCurrent()

            sut.onBackClick()
            advanceUntilIdle()

            assertTrue(navigator.isNavigateBackCalled)
        }
}
