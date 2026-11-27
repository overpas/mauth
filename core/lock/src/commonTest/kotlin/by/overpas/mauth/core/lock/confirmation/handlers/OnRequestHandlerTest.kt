package by.overpas.mauth.core.lock.confirmation.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.FakeLockSettings
import by.overpas.mauth.core.lock.FakeScreenLock
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Intent
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Label
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnRequestHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `the lock off confirms at once with the key`() =
        runTest(testDispatcher) {
            val sut = OnRequestHandler(FakeLockSettings(Result.success(false)), FakeScreenLock())
            val expected = listOf(Label.Confirmed("export"))

            with(scope) { sut.runWith(Intent.OnRequest("export")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock off shows no prompt`() =
        runTest(testDispatcher) {
            val sut = OnRequestHandler(FakeLockSettings(Result.success(false)), FakeScreenLock())
            val expected = emptyList<Message>()

            with(scope) { sut.runWith(Intent.OnRequest("export")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock on requests the prompt for the key`() =
        runTest(testDispatcher) {
            val sut = OnRequestHandler(FakeLockSettings(Result.success(true)), FakeScreenLock())
            val expected = listOf(Message.PromptRequested("remove"))

            with(scope) { sut.runWith(Intent.OnRequest("remove")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the lock on confirms nothing before the prompt answers`() =
        runTest(testDispatcher) {
            val sut = OnRequestHandler(FakeLockSettings(Result.success(true)), FakeScreenLock())
            val expected = emptyList<Label>()

            with(scope) { sut.runWith(Intent.OnRequest("remove")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `a flag that cannot be read requests the prompt`() =
        runTest(testDispatcher) {
            val failure = IllegalStateException("failed")
            val sut = OnRequestHandler(FakeLockSettings(Result.failure(failure)), FakeScreenLock())
            val expected = listOf(Message.PromptRequested("sync-on"))

            with(scope) { sut.runWith(Intent.OnRequest("sync-on")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a platform with no lock confirms at once`() =
        runTest(testDispatcher) {
            val failure = IllegalStateException("failed")
            val sut = OnRequestHandler(
                FakeLockSettings(Result.failure(failure)),
                FakeScreenLock(isSupported = false),
            )
            val expected = listOf(Label.Confirmed("export"))

            with(scope) { sut.runWith(Intent.OnRequest("export")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.publishedLabels

            assertEquals(expected, actual)
        }
}
