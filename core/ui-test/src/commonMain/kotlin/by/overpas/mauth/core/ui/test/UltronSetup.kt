package by.overpas.mauth.core.ui.test

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.atiurin.ultron.core.compose.ComposeTestContainer
import com.atiurin.ultron.core.compose.UltronComposeTestEnvironment
import com.atiurin.ultron.core.compose.config.UltronComposeConfig

fun configureUltron() {
    UltronComposeConfig.params.operationTimeoutMs = UI_TEST_TIMEOUT_MILLIS
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.initUltron() {
    configureUltron()
    ComposeTestContainer.init(
        UltronComposeTestEnvironment(
            provider = this,
            density = density,
            mainClock = mainClock,
        ),
    )
}
