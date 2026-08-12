package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnSecretChangeIntentHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Nothing>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val handler = OnSecretChangeIntentHandler()

    @Test
    fun `Message OnSecretChange is dispatched`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnSecretChange("secret"))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.SecretChanged("secret"))
    }
}
