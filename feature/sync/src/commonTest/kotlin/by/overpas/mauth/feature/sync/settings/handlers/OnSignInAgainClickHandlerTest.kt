package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class OnSignInAgainClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val now = Instant.fromEpochSeconds(1_800_000_000L)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(
            State(
                overview = SyncOverview(
                    account = GoogleAccount("me@example.com"),
                    status = SyncStatus(lastSync = null, error = null),
                    readAt = now,
                ),
            ),
        ),
        context = testDispatcher,
    )

    @Test
    fun `the sign in starts with the account of the device`() =
        runTest(testDispatcher) {
            val sut = OnSignInAgainClickHandler()
            val expected = listOf(Action.StartSignIn(loginHint = GoogleAccount("me@example.com")))

            with(scope) { sut.runWith(Intent.OnSignInAgainClick) }
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }
}
