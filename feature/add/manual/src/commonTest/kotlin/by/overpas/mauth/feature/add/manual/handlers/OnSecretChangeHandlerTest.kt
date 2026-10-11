package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.NameValidator
import by.overpas.mauth.feature.add.manual.SecretError
import by.overpas.mauth.feature.add.manual.SecretValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

internal class OnSecretChangeHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = OnSecretChangeHandler(
        secretValidator = SecretValidator(),
        validator = AddManualValidator(
            nameValidator = NameValidator(),
            secretValidator = SecretValidator(),
        ),
    )

    @Test
    fun `Message OnSecretChange is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretChanged("JBSWY3DPFQQHO33SNRSCC")

            sut.runWith(Intent.OnSecretChange("JBSWY3DPFQQHO33SNRSCC"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `emptied secret dispatches Empty`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretErrorChanged(SecretError.Empty)

            sut.runWith(Intent.OnSecretChange(""))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `bad character dispatches InvalidBase32`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretErrorChanged(SecretError.InvalidBase32)

            sut.runWith(Intent.OnSecretChange("Hello, World!"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `complete secret dispatches no error`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretErrorChanged(null)

            sut.runWith(Intent.OnSecretChange("JBSWY3DPEHPK3PXP"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `incomplete secret dispatches no error and forwards the length check`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.SecretErrorChanged(null)) to listOf(Action.CheckSecretLength("JBS"))

            sut.runWith(Intent.OnSecretChange("JBS"))
            testDispatcher.scheduler.runCurrent()
            val actual = dispatchedMessages.filterIsInstance<Message.SecretErrorChanged>() to forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `Save is not enabled while the name is missing`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SaveEnabledChanged(false)

            sut.runWith(Intent.OnSecretChange("JBSWY3DPEHPK3PXP"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
