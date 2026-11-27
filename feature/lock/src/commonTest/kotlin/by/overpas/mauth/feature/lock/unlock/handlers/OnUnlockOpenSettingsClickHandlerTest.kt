package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.lock.FakeScreenLock
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnUnlockOpenSettingsClickHandlerTest {

    @Test
    fun `the system settings open`() {
        val screenLock = FakeScreenLock(isScreenLockSet = false)
        val sut = OnUnlockOpenSettingsClickHandler(screenLock)
        val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
        val expected = 1

        with(scope) { sut.runWith(Intent.OnOpenSettingsClick) }
        val actual = screenLock.openSettingsCount

        assertEquals(expected, actual)
    }
}
