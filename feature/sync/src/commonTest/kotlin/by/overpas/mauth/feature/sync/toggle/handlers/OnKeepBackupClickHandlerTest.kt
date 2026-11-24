package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.toggle.SyncOverview
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.syncOverviewLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnKeepBackupClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val googleAccountStore = FakeGoogleAccountStore(GoogleAccount("me@example.com"))
    private val syncStatusStore = FakeSyncStatusStore()
    private val syncSwitch = FakeSyncSwitch(googleAccountStore, syncStatusStore)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(account = GoogleAccount("me@example.com"))),
        context = testDispatcher,
    )
    private val sut = OnKeepBackupClickHandler(
        syncSwitch = syncSwitch,
        syncOverviewLoader = syncOverviewLoader(googleAccountStore, syncStatusStore),
    )

    @Test
    fun `sync turns off`() =
        runTest(testDispatcher) {
            val expected = 1

            with(scope) { sut.runWith(Intent.OnKeepBackupClick) }
            testScheduler.advanceUntilIdle()
            val actual = syncSwitch.turnOffCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the sheet closes`() =
        runTest(testDispatcher) {
            val expected = Message.SheetChanged(null)

            with(scope) { sut.runWith(Intent.OnKeepBackupClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertContains(actual, expected)
        }

    @Test
    fun `the switch shows off`() =
        runTest(testDispatcher) {
            val expected = Message.OverviewLoaded(
                SyncOverview(
                    account = null,
                    status = SyncStatus(lastSync = null, error = null),
                    lastSync = null,
                ),
            )

            with(scope) { sut.runWith(Intent.OnKeepBackupClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertContains(actual, expected)
        }
}
