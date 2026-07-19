package by.overpass.mauth.core.system.time

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraph
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotEquals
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
        val time2 = currentTimeProvider()

        assertNotEquals(time1, time2)
    }
}

@DependencyGraph(AppScope::class)
internal interface CurrentTimeProviderTestGraph {

    fun inject(test: CurrentTimeProviderTest)
}
