package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.NameError
import by.overpas.mauth.feature.add.manual.NameValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnNameChangeIntentHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val nameValidator = NameValidator.Impl()
    private val handler = OnNameChangeIntentHandler(
        nameValidator = nameValidator,
    )

    @Test
    fun `Message NameChanged is dispatched`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnNameChange("GitHub"))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.NameChanged("GitHub"))
    }

    @Test
    fun `Message NameErrorChanged null dispatched when name is valid`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnNameChange("GitHub"))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.NameErrorChanged(null))
    }

    @Test
    fun `Message NameErrorChanged Empty dispatched when name is empty`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnNameChange(""))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.NameErrorChanged(NameError.Empty))
    }
}
