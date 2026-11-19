package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.SyncError
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.toggle.LastSyncMapper
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ObserveHandlerTest {

    private val now = Instant.fromEpochSeconds(1_800_000_000L)

    @Test
    fun `the account is observed`() =
        runTest {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = backgroundScope.coroutineContext,
            )
            val sut = ObserveHandler(
                accountStore = FakeGoogleAccountStore("me@example.com"),
                statusStore = FakeSyncStatusStore(),
                lastSyncMapper = LastSyncMapper(),
                currentTime = { now },
            )
            val expected = Message.AccountChanged("me@example.com")

            with(scope) { sut.runWith(Action.Observe) }
            testScheduler.runCurrent()
            val actual = scope.dispatchedMessages

            assertContains(actual, expected)
        }

    @Test
    fun `the status is observed with the time of the last sync`() =
        runTest {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = backgroundScope.coroutineContext,
            )
            val status = SyncStatus(lastSync = now - 5.minutes, error = SyncError.NoConnection)
            val sut = ObserveHandler(
                accountStore = FakeGoogleAccountStore(),
                statusStore = FakeSyncStatusStore(status),
                lastSyncMapper = LastSyncMapper(),
                currentTime = { now },
            )
            val expected = Message.StatusChanged(status, LastSync.MinutesAgo(5))

            with(scope) { sut.runWith(Action.Observe) }
            testScheduler.runCurrent()
            val actual = scope.dispatchedMessages

            assertContains(actual, expected)
        }
}
