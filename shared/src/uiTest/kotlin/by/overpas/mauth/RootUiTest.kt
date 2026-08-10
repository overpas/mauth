package by.overpas.mauth

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.di.RootGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RootUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val rootGraph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = componentContext,
            rootDependencies = FakeRootDependencies(),
        )
    private val component = rootGraph.rootComponent

    @Test
    fun testRootIsDisplayed() = runComposeUiTest {
        with(
            receiver = RootPage(
                composeUiTest = this,
                component = component,
            )
        ) {
            setContent()

            assertChildrenDisplayed()
        }
    }
}
