package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.start
import com.arkivanov.essenty.lifecycle.stop
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class LifecycleStopsTest {

    @Test
    fun `each stop is told until the lifecycle is destroyed`() =
        runTest {
            val sut = LifecycleRegistry()
            sut.resume()
            val stops = async { sut.stops().toList() }
            testScheduler.runCurrent()
            val expected = listOf(Unit, Unit)

            sut.stop()
            sut.start()
            sut.stop()
            sut.destroy()
            val actual = stops.await()

            assertEquals(expected, actual)
        }

    @Test
    fun `destroying a resumed lifecycle tells its stop`() =
        runTest {
            val sut = LifecycleRegistry()
            sut.resume()
            val stops = async { sut.stops().toList() }
            testScheduler.runCurrent()
            val expected = listOf(Unit)

            sut.destroy()
            val actual = stops.await()

            assertEquals(expected, actual)
        }
}
