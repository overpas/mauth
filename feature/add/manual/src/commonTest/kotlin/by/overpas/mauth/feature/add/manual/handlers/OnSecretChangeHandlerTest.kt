package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.SecretError
import by.overpas.mauth.feature.add.manual.SecretValidator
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
    private val secretValidator = SecretValidator()
    private val handler = OnSecretChangeHandler(
        secretValidator = secretValidator,
    )

    @Test
    fun `Message OnSecretChange is dispatched`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnSecretChange("JBSWY3DPFQQHO33SNRSCC"))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.SecretChanged("JBSWY3DPFQQHO33SNRSCC"))
    }

    @Test
    fun `Message OnSecretErrorChange Empty dispatched when secret is empty`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnSecretChange(""))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.SecretErrorChanged(SecretError.Empty))
    }

    @Test
    fun `Message OnSecretErrorChange InvalidBase32 dispatched when secret is invalid`() =
        with(testSafeCoroutineExecutorScope) {
            handler.runWith(Intent.OnSecretChange("Hello, World!"))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, Message.SecretErrorChanged(SecretError.InvalidBase32))
        }
}
