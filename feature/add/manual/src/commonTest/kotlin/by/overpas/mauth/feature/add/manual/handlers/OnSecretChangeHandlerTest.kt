package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnSecretChangeHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = OnSecretChangeHandler()

    @Test
    fun `Message OnSecretChange is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretChanged("JBSWY3DPFQQHO33SNRSCC")

            sut.runWith(Intent.OnSecretChange("JBSWY3DPFQQHO33SNRSCC"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message SecretErrorChanged null dispatched when secret is emptied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretErrorChanged(null)

            sut.runWith(Intent.OnSecretChange(""))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message SecretErrorChanged null dispatched when secret is not Base32`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.SecretErrorChanged(null)

            sut.runWith(Intent.OnSecretChange("Hello, World!"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
