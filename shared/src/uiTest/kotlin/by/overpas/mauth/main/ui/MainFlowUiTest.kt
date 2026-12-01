package by.overpas.mauth.main.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.scan.ui.ScanPage
import by.overpas.mauth.main.FakeMainFlowDependencies
import by.overpas.mauth.main.di.MainFlowGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MainFlowUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val mainFlowGraph = createGraphFactory<MainFlowGraph.Factory>()
        .create(
            componentContext = componentContext,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )
    private val component = mainFlowGraph.mainFlowComponent

    @Test
    fun testChildrenAreDisplayed() =
        runUltronUiTest {
            with(MainFlowPage) {
                setContent(component)

                assertChildrenDisplayed()
            }
        }

    @Test
    fun testScanIsDisplayed() =
        runUltronUiTest {
            mainFlowGraph.navigator.navigateToScan()

            with(MainFlowPage) {
                setContent(component)

                ScanPage.assertRootContainerIsDisplayed()
            }
        }
}
