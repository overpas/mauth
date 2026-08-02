package by.overpass.mauth.feature.otp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpass.mauth.feature.otp.di.OtpGraph
import by.overpass.mauth.feature.otp.test.ComposeUiTestBase
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class OtpUiTest : ComposeUiTestBase() {

    private val graph = createGraphFactory<OtpGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            dependencies = FakeOtpDependencies(),
        )
    private val component = graph.component

    @BeforeTest
    fun setup() {
        isAssertOnMainThreadEnabled = false
    }

    @Test
    fun test123456otpIsDisplayed() = runComposeUiTest {
        with(
            receiver = OtpPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertDisplayedOtpEquals("123456")
        }
    }
}
