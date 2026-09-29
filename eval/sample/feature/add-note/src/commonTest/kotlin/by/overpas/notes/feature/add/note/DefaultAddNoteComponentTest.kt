package by.overpas.notes.feature.add.note

import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.notes.feature.add.note.di.AddNoteGraph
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
class DefaultAddNoteComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val navigator = FakeAddNoteNavigator()
    private val graph = createGraphFactory<AddNoteGraph.Factory>()
        .create(
            dependencies = FakeAddNoteAppDependencies(mainDispatcher = testDispatcher),
            rootDependencies = FakeAddNoteRootDependencies(addNoteNavigator = navigator),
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
    fun `typed content enables save`() =
        runTest(testDispatcher) {
            val expected = AddNoteState(content = "Buy milk", isSaveEnabled = true)
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            sut.state.collectCurrentOnBackground()

            sut.onContentChange("Buy milk")
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `onDismiss closes the sheet`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.onDismiss()
            advanceUntilIdle()

            assertTrue(navigator.isCloseCalled)
        }

    @Test
    fun `onSaveClick closes the sheet`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.onSaveClick()
            advanceUntilIdle()

            assertTrue(navigator.isCloseCalled)
        }
}
