package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.lock.FakeScreenLock
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnSetUpScreenLockClickHandlerTest {

    @Test
    fun `the system settings open`() {
        val screenLock = FakeScreenLock(isScreenLockSet = false)
        val sut = OnSetUpScreenLockClickHandler(screenLock)
        val scope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
        val expected = 1

        with(scope) { sut.runWith(Intent.OnSetUpScreenLockClick) }
        val actual = screenLock.openSettingsCount

        assertEquals(expected, actual)
    }
}
