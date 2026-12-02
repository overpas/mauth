package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnTurnOnConfirmedHandlerTest {

    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = StandardTestDispatcher(),
    )
    private val sut = OnTurnOnConfirmedHandler()

    @Test
    fun `the sign in starts with no account hint`() =
        with(scope) {
            val expected = listOf(Action.StartSignIn(loginHint = null))

            sut.runWith(Intent.OnTurnOnConfirmed)
            val actual = forwardedActions

            assertEquals(expected, actual)
        }
}
