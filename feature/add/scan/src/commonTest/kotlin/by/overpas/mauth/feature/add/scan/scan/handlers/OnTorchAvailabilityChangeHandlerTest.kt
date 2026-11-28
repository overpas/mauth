package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnTorchAvailabilityChangeHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnTorchAvailabilityChangeHandler()

    @Test
    fun `availability of the torch is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.TorchAvailabilityChanged(isAvailable = true))

            sut.runWith(Intent.OnTorchAvailabilityChange(isAvailable = true))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `missing torch is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.TorchAvailabilityChanged(isAvailable = false))

            sut.runWith(Intent.OnTorchAvailabilityChange(isAvailable = false))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
