package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnAdditionalPropertiesClickHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )

    private val sut = OnAdditionalPropertiesClickHandler()

    @Test
    fun `Message ToggleAdditionalProperties dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnAdditionalPropertiesClick)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, Message.ToggleAdditionalProperties)
        }
}
