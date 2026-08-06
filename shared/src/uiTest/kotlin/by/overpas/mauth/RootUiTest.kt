package by.overpas.mauth

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RootUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val rootChildFactory = FakeDefaultRootChildFactory()
    private val component = DefaultRootComponent(
        context = componentContext,
        childFactory = rootChildFactory,
    )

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
