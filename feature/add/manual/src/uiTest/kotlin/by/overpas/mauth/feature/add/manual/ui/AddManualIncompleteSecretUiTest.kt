package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.manual.FakeAddManualAppDependencies
import by.overpas.mauth.feature.add.manual.FakeAddManualNavigator
import by.overpas.mauth.feature.add.manual.FakeAddManualRootDependencies
import by.overpas.mauth.feature.add.manual.SecretError
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class AddManualIncompleteSecretUiTest : ComposeUiTestBase() {

    private val scheduler = TestCoroutineScheduler()
    private val testDispatcher = UnconfinedTestDispatcher(scheduler)
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
            rootDependencies = FakeAddManualRootDependencies(addManualNavigator = FakeAddManualNavigator()),
        )
    private val component = graph.componentFactory.create(
        DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
    )

    @Test
    fun testIncompleteSecretErrorIsDisplayedAfterOneSecond() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBS")
                scheduler.advanceTimeBy(1_100L)
                scheduler.runCurrent()
                waitForIdle()
                waitUntil { component.state.value.secretError == SecretError.Incomplete }

                assertSecretErrorIsDisplayed()
            }
        }

    @Test
    fun testIncompleteSecretErrorIsNotDisplayedBeforeOneSecond() =
        runUltronUiTest {
            with(AddManualPage) {
                setContent(component)

                typeSecret("JBS")
                scheduler.advanceTimeBy(500L)
                scheduler.runCurrent()

                assertSecretErrorIsNotDisplayed()
            }
        }
}
