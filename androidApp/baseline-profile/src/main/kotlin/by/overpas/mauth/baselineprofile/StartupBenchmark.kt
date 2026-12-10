package by.overpas.mauth.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import by.overpas.mauth.baselineprofile.MauthStartup.startAndWaitForAccounts
import org.junit.Rule
import org.junit.Test

private const val ITERATIONS = 10

class StartupBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun withoutProfile() {
        benchmarkRule.measureRepeated(
            packageName = MauthStartup.packageName,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = CompilationMode.None(),
            startupMode = StartupMode.COLD,
            iterations = ITERATIONS,
        ) {
            startAndWaitForAccounts()
        }
    }

    @Test
    fun withProfile() {
        benchmarkRule.measureRepeated(
            packageName = MauthStartup.packageName,
            metrics = listOf(StartupTimingMetric()),
            compilationMode = CompilationMode.Partial(BaselineProfileMode.Require),
            startupMode = StartupMode.COLD,
            iterations = ITERATIONS,
        ) {
            startAndWaitForAccounts()
        }
    }
}
