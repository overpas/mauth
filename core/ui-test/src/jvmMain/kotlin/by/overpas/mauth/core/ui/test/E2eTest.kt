package by.overpas.mauth.core.ui.test

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.atiurin.ultron.core.config.UltronCommonConfig

@ExperimentalTestApi
fun runE2eTest(
    content: @Composable () -> Unit,
    block: suspend DesktopComposeUiTest.() -> Unit,
) {
    runDesktopComposeUiTest {
        configureInstrumentedTest()
        UltronCommonConfig.addListener(RepeatedActionAllureListener)
        setContent(content)
        block()
    }
}
