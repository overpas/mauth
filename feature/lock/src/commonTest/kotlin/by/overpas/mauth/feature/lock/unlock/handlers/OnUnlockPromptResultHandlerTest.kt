package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.feature.lock.FakeAppLock
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnUnlockPromptResultHandlerTest {

    private val appLock = FakeAppLock(AppLockState.Locked)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
        stateFlow = MutableStateFlow(State(isChecking = false, isPromptRequested = true)),
        context = StandardTestDispatcher(),
    )
    private val sut = OnUnlockPromptResultHandler(appLock)

    @Test
    fun `a confirmed prompt unlocks the app`() {
        val expected = AppLockState.Unlocked

        with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Confirmed)) }
        val actual = appLock.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `a cancelled prompt keeps the app locked`() {
        val expected = AppLockState.Locked

        with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Cancelled)) }
        val actual = appLock.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed prompt keeps the app locked`() {
        val expected = AppLockState.Locked

        with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Failed)) }
        val actual = appLock.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `every result answers the prompt`() {
        val expected = listOf(Message.PromptAnswered)

        with(scope) { sut.runWith(Intent.OnPromptResult(DeviceAuthResult.Cancelled)) }
        val actual = scope.dispatchedMessages

        assertEquals(expected, actual)
    }
}
