package by.overpass.mauth.feature.otp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpass.mauth.feature.otp.test.ComposeUiTestBase
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class OtpUiTest : ComposeUiTestBase() {

    private val component = DefaultOtpComponent(DefaultComponentContext(LifecycleRegistry()))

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
