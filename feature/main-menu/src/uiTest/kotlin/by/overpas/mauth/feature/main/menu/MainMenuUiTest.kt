package by.overpas.mauth.feature.main.menu

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.main.menu.di.MainMenuGraph
import by.overpas.mauth.feature.main.menu.ui.MainMenuPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MainMenuUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED))
    private val fakeMainMenuNavigator = FakeMainMenuNavigator()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val graph = createGraphFactory<MainMenuGraph.Factory>()
        .create(
            dependencies = FakeMainMenuAppDependencies(
                mainDispatcher = UnconfinedTestDispatcher(),
            ),
            rootDependencies = FakeMainMenuRootDependencies(
                navigator = fakeMainMenuNavigator,
            ),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun testMainMenuContentIsDisplayed() =
        runUltronUiTest {
            with(MainMenuPage) {
                setContent(component)

                assertMainMenuRootContainerIsDisplayed()
            }
        }

    @Test
    fun testAddButtonIsDisplayed() =
        runUltronUiTest {
            with(MainMenuPage) {
                setContent(component)

                assertAddButtonIsDisplayed()
            }
        }

    @Test
    fun testNavigateToAddManuallyWhenAddButtonClicked() =
        runUltronUiTest {
            with(MainMenuPage) {
                setContent(component)

                clickAddButton()
                awaitIdle()

                assertTrue(fakeMainMenuNavigator.isNavigateToAddManuallyCalled)
            }
        }
}
