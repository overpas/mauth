package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import org.junit.Rule
import org.junit.Test

private const val ITERATIONS = 10
private const val ACCOUNTS_TIMEOUT_MILLIS = 15_000L

class StartupBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun withoutProfile() {
        val targetPackage = checkNotNull(
            InstrumentationRegistry.getArguments().getString("targetAppId"),
        ) {
            "The instrumentation arguments have no targetAppId"
        }

        benchmarkRule.measureRepeated(
            packageName = targetPackage,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = CompilationMode.None(),
            startupMode = StartupMode.COLD,
            iterations = ITERATIONS,
        ) {
            pressHome()
            startActivityAndWait()
            check(
                UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
                    .wait(
                        Until.hasObject(By.res(AccountsTags.ROOT_CONTAINER)),
                        ACCOUNTS_TIMEOUT_MILLIS,
                    ),
            ) {
                "The accounts screen did not appear"
            }
        }
    }

    @Test
    fun withProfile() {
        val targetPackage = checkNotNull(
            InstrumentationRegistry.getArguments().getString("targetAppId"),
        ) {
            "The instrumentation arguments have no targetAppId"
        }

        benchmarkRule.measureRepeated(
            packageName = targetPackage,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = CompilationMode.Partial(BaselineProfileMode.Require),
            startupMode = StartupMode.COLD,
            iterations = ITERATIONS,
        ) {
            pressHome()
            startActivityAndWait()
            check(
                UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
                    .wait(
                        Until.hasObject(By.res(AccountsTags.ROOT_CONTAINER)),
                        ACCOUNTS_TIMEOUT_MILLIS,
                    ),
            ) {
                "The accounts screen did not appear"
            }
        }
    }
}
