package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnHashingAlgorithmChangeIntentHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val handler = OnHashingAlgorithmChangeIntentHandler()

    @Test
    fun `Message HashingAlgorithmChanged is dispatched`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnHashingAlgorithmChange(HashingAlgorithm.SHA256))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.HashingAlgorithmChanged(HashingAlgorithm.SHA256))
    }
}
