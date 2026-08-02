package by.overpas.mauth

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.test.ComposeUiTestBase
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RootUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val rootChildFactory = DefaultRootChildFactory(
        otpDependencies = FakeOtpDependencies(),
    ) as RootChildFactory<Any>

    @BeforeTest
    fun setup() {
        isAssertOnMainThreadEnabled = false
    }

    @Test
    fun testRootIsDisplayed() = runComposeUiTest {
        with(
            receiver = RootPage(
                composeUiTest = this,
                component = DefaultRootComponent(
                    context = componentContext,
                    childFactory = rootChildFactory,
                ),
            )
        ) {
            setContent()

            assertChildrenDisplayed()
        }
    }
}
