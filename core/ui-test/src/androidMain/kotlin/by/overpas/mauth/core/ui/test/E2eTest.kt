package by.overpas.mauth.core.ui.test

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@ExperimentalTestApi
inline fun <reified A : ComponentActivity> runE2eTest(
    testTimeout: Duration = 60.seconds,
    noinline block: suspend AndroidComposeUiTest<A>.() -> Unit,
) {
    runAndroidComposeUiTest<A>(testTimeout = testTimeout) {
        configureInstrumentedTest()
        configureAllure()
        block()
    }
}
