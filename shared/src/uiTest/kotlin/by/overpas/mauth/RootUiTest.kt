package by.overpas.mauth

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.di.RootGraph
import by.overpas.mauth.feature.add.scan.ui.ScanPage
import by.overpas.mauth.ui.RootPage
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
    private val rootGraph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = componentContext,
            rootDependencies = FakeRootDependencies(),
        )
    private val component = rootGraph.rootComponent

    @Test
    fun testRootIsDisplayed() =
        runUltronUiTest {
            with(RootPage) {
                setContent(component)

                assertChildrenDisplayed()
            }
        }

    @Test
    fun testScanIsDisplayed() =
        runUltronUiTest {
            rootGraph.navigator.navigateToScan()

            with(RootPage) {
                setContent(component)

                ScanPage.assertRootContainerIsDisplayed()
            }
        }
}
