package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnKeepCopyClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val syncSwitch = FakeSyncSwitch(
        FakeGoogleAccountStore("me@example.com"),
        FakeSyncStatusStore(),
    )
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(email = "me@example.com")),
        context = testDispatcher,
    )
    private val sut = OnKeepCopyClickHandler(syncSwitch)

    @Test
    fun `sync turns off`() =
        runTest(testDispatcher) {
            val expected = 1

            with(scope) { sut.runWith(Intent.OnKeepCopyClick) }
            testScheduler.advanceUntilIdle()
            val actual = syncSwitch.turnOffCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the sheet closes`() =
        runTest(testDispatcher) {
            val expected = listOf(Message.SheetChanged(null))

            with(scope) { sut.runWith(Intent.OnKeepCopyClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
