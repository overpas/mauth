package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.feature.main.menu.di.MainMenuGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultMainMenuComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val fakeMainMenuNavigator = FakeMainMenuNavigator()
    private val graph = createGraphFactory<MainMenuGraph.Factory>()
        .create(
            dependencies = FakeMainMenuDependencies(
                mainDispatcher = testDispatcher,
                navigator = fakeMainMenuNavigator,
            ),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun `onAddClick invokes navigator`() = runTest(testDispatcher) {
        component.onAddClick()
        runCurrent()
        advanceUntilIdle()

        assertTrue(fakeMainMenuNavigator.navigateToAddManuallyCalled)
    }
}
