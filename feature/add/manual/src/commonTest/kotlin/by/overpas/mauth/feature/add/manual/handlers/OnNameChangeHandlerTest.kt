package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.NameError
import by.overpas.mauth.feature.add.manual.NameValidator
import by.overpas.mauth.feature.add.manual.SecretValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnNameChangeHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = OnNameChangeHandler(
        nameValidator = NameValidator(),
        validator = AddManualValidator(
            nameValidator = NameValidator(),
            secretValidator = SecretValidator(),
        ),
    )

    @Test
    fun `Message NameChanged is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NameChanged("GitHub")

            sut.runWith(Intent.OnNameChange("GitHub"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message NameErrorChanged null dispatched when name is valid`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NameErrorChanged(null)

            sut.runWith(Intent.OnNameChange("GitHub"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `emptied name dispatches the Empty error`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NameErrorChanged(NameError.Empty)

            sut.runWith(Intent.OnNameChange(""))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Save is not enabled when the secret is missing`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SaveEnabledChanged(false)

            sut.runWith(Intent.OnNameChange("GitHub"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
