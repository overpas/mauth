package by.overpass.mauth.core.system.time

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraph
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

internal class CurrentTimeProviderTest {

    @Inject
    private lateinit var currentTimeProvider: () -> Instant

    @BeforeTest
    fun setup() {
        createGraph<CurrentTimeProviderTestGraph>()
            .inject(this)
    }

    @Test
    fun testCurrentTimeProvided() {
        val actual = currentTimeProvider()

        assertTrue {
            val currentTimeInstant = Clock.System.now()
            actual in currentTimeInstant - 20.milliseconds..currentTimeInstant + 20.milliseconds
        }
    }

    @Test
    fun testDifferentTimeProvided() {
        val time1 = currentTimeProvider()
        // Spin past the platform's clock resolution — iOS only resolves to
        // microseconds, so two adjacent calls can land on the same instant.
        val threshold = time1 + 1.milliseconds
        while (Clock.System.now() < threshold) {
            // busy wait
        }
        val time2 = currentTimeProvider()

        assertTrue(time2 > time1)
    }
}

@DependencyGraph(AppScope::class)
internal interface CurrentTimeProviderTestGraph {

    fun inject(test: CurrentTimeProviderTest)
}
