package by.overpas.mauth.feature.main.menu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.main.menu.di.MainMenuGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MainMenuUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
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
    fun testMainMenuContentIsDisplayed() = runComposeUiTest {
        with(
            receiver = MainMenuPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertMainMenuRootContainerIsDisplayed()
        }
    }

    @Test
    fun testAddButtonIsDisplayed() = runComposeUiTest {
        with(
            receiver = MainMenuPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertAddButtonIsDisplayed()
        }
    }

    @Test
    fun testNavigateToAddManuallyWhenAddButtonClicked() = runComposeUiTest {
        with(
            receiver = MainMenuPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            clickAddButton()
            awaitIdle()

            assertTrue(fakeMainMenuNavigator.navigateToAddManuallyCalled)
        }
    }
}
