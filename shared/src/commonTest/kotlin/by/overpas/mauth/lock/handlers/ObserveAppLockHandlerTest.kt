package by.overpas.mauth.lock.handlers

import by.overpas.mauth.FakeAppLock
import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.lock.RootLockStore.Action
import by.overpas.mauth.lock.RootLockStore.Message
import by.overpas.mauth.lock.RootLockStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class ObserveAppLockHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
        stateFlow = MutableStateFlow(State(isAppHidden = false)),
        context = testDispatcher,
    )

    @Test
    fun `a checking app is hidden`() =
        runTest(testDispatcher) {
            val sut = ObserveAppLockHandler(FakeAppLock(AppLockState.Checking), testDispatcher)
            val expected = listOf(Message.AppHiddenChanged(isAppHidden = true))

            with(scope) { sut.runWith(Action.ObserveAppLock) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a locked app is hidden`() =
        runTest(testDispatcher) {
            val sut = ObserveAppLockHandler(FakeAppLock(AppLockState.Locked), testDispatcher)
            val expected = listOf(Message.AppHiddenChanged(isAppHidden = true))

            with(scope) { sut.runWith(Action.ObserveAppLock) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `an unlocked app is not hidden`() =
        runTest(testDispatcher) {
            val sut = ObserveAppLockHandler(FakeAppLock(AppLockState.Unlocked), testDispatcher)
            val expected = listOf(Message.AppHiddenChanged(isAppHidden = false))

            with(scope) { sut.runWith(Action.ObserveAppLock) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the app lock changes are followed`() =
        runTest(testDispatcher) {
            val appLock = FakeAppLock(AppLockState.Unlocked)
            val sut = ObserveAppLockHandler(appLock, testDispatcher)
            val expected = listOf(
                Message.AppHiddenChanged(isAppHidden = false),
                Message.AppHiddenChanged(isAppHidden = true),
                Message.AppHiddenChanged(isAppHidden = false),
            )

            with(scope) { sut.runWith(Action.ObserveAppLock) }
            testScheduler.advanceUntilIdle()
            appLock.lock()
            testScheduler.advanceUntilIdle()
            appLock.unlock()
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
