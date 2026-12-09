package by.overpas.mauth.core.ui.test

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled
import com.atiurin.ultron.core.config.UltronCommonConfig
import kotlin.time.Duration.Companion.milliseconds

@ExperimentalTestApi
inline fun <reified A : ComponentActivity> runE2eTest(
    noinline block: suspend AndroidComposeUiTest<A>.() -> Unit,
) {
    runAndroidComposeUiTest<A>(testTimeout = E2E_TEST_RUN_TIMEOUT_MILLIS.milliseconds) {
        configureInstrumentedTest()
        configureAllure()
        UltronCommonConfig.addListener(RepeatedActionAllureListener)
        isAssertOnMainThreadEnabled = true
        AutoCloseable { isAssertOnMainThreadEnabled = false }.use { block() }
    }
}
