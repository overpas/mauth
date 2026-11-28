package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnConsentShownHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(signInRequest = SignInRequest(loginHint = null))),
            context = testDispatcher,
        )
    private val sut = OnConsentShownHandler()

    @Test
    fun `the request is cleared`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.SignInRequested(null))

            sut.runWith(Intent.OnConsentShown)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
