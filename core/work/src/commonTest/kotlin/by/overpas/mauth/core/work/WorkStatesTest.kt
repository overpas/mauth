package by.overpas.mauth.core.work

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class WorkStatesTest {

    private val off = WorkState(isOn = false, isDue = false)
    private val turnedOn = WorkState(isOn = true, isDue = true)
    private val onAtStart = WorkState(isOn = true, isDue = false)

    @Test
    fun `a change from off to on runs the work`() =
        runTest {
            val sut = flowOf(false, true)
            val expected = listOf(off, turnedOn)

            val actual = sut.toWorkStates(runsAtStart = false).toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the first value on does not run the work when it does not run at start`() =
        runTest {
            val sut = flowOf(true)
            val expected = listOf(onAtStart)

            val actual = sut.toWorkStates(runsAtStart = false).toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the first value on runs the work when it runs at start`() =
        runTest {
            val sut = flowOf(true)
            val expected = listOf(turnedOn)

            val actual = sut.toWorkStates(runsAtStart = true).toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the first value off does not run the work`() =
        runTest {
            val sut = flowOf(false)
            val expected = listOf(off)

            val actual = sut.toWorkStates(runsAtStart = true).toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `a change to off stops the regular runs`() =
        runTest {
            val sut = flowOf(true, false)
            val expected = listOf(onAtStart, off)

            val actual = sut.toWorkStates(runsAtStart = false).toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `a repeated value is not a change`() =
        runTest {
            val sut = flowOf(false, false, true, true)
            val expected = listOf(off, turnedOn)

            val actual = sut.toWorkStates(runsAtStart = false).toList()

            assertEquals(expected, actual)
        }
}
