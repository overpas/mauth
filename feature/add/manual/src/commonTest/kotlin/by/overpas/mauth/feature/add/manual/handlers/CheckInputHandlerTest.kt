package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.NameValidator
import by.overpas.mauth.feature.add.manual.SecretValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class CheckInputHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = CheckInputHandler(
        validator = AddManualValidator(
            nameValidator = NameValidator(),
            secretValidator = SecretValidator(),
        ),
    )

    @Test
    fun `empty input disables Save and reports missing input`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.InputChecked(
                isSaveEnabled = false,
                isRequiredInputMissing = true,
            )

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `valid name and complete secret enable Save`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(name = "GitHub", secret = "jbsw y3dp ehpk 3pxp")
            val expected = Message.InputChecked(
                isSaveEnabled = true,
                isRequiredInputMissing = false,
            )

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `incomplete secret disables Save without missing input`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(name = "GitHub", secret = "JBS")
            val expected = Message.InputChecked(
                isSaveEnabled = false,
                isRequiredInputMissing = false,
            )

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `blank name reports missing input`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(name = "  ", secret = "JBSWY3DPEHPK3PXP")
            val expected = Message.InputChecked(
                isSaveEnabled = false,
                isRequiredInputMissing = true,
            )

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
