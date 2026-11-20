package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncCopyDeleter
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.syncStateLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnDeleteConfirmClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val accountStore = FakeGoogleAccountStore("me@example.com")
    private val statusStore = FakeSyncStatusStore()
    private val syncSwitch = FakeSyncSwitch(accountStore, statusStore)
    private val loader = syncStateLoader(accountStore, statusStore)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(email = "me@example.com", sheet = SyncSheet.Delete)),
        context = testDispatcher,
    )

    @Test
    fun `the copy is deleted and sync turns off`() =
        runTest(testDispatcher) {
            val copyDeleter = FakeSyncCopyDeleter()
            val sut = OnDeleteConfirmClickHandler(
                copyDeleter = copyDeleter,
                syncSwitch = syncSwitch,
                loader = loader,
            )
            val expected = 1 to 1

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = copyDeleter.deleteCount to syncSwitch.turnOffCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the sheet closes after the copy is deleted`() =
        runTest(testDispatcher) {
            val sut = OnDeleteConfirmClickHandler(
                copyDeleter = FakeSyncCopyDeleter(),
                syncSwitch = syncSwitch,
                loader = loader,
            )
            val expected = listOf(
                Message.DeletingChanged(isDeleting = true),
                Message.AccountChanged(null),
                Message.StatusChanged(SyncStatus(lastSync = null, error = null), lastSync = null),
                Message.SheetChanged(null),
                Message.DeletingChanged(isDeleting = false),
            )

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed delete keeps sync on and the sheet open`() =
        runTest(testDispatcher) {
            val failure = GoogleException.NoConnection()
            val sut = OnDeleteConfirmClickHandler(
                copyDeleter = FakeSyncCopyDeleter(Result.failure(failure)),
                syncSwitch = syncSwitch,
                loader = loader,
            )
            val expected = listOf(
                Message.DeletingChanged(isDeleting = true),
                Message.DeletingChanged(isDeleting = false),
            ) to 0

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to syncSwitch.turnOffCount

            assertEquals(expected, actual)
        }
}
