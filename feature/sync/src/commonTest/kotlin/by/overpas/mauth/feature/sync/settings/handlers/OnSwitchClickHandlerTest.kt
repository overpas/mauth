package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.TurnOffStep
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

class OnSwitchClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val now = Instant.fromEpochSeconds(1_800_000_000L)
    private val sut = OnSwitchClickHandler()

    @Test
    fun `an account on asks what happens to the backup`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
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
            val expected = listOf(Message.TurnOffStepChanged(TurnOffStep.ChooseBackupFate))

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `no account starts the sign in with no account hint`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = testDispatcher,
            )
            val expected = listOf(Action.StartSignIn(loginHint = null))

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }
}
