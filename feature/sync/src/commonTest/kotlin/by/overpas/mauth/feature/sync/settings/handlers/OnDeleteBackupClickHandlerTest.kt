package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnDeleteBackupClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State()),
            context = testDispatcher,
        )
    private val sut = OnDeleteBackupClickHandler()

    @Test
    fun `the deletion waits for a confirmation`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.TurnOffStepChanged(TurnOffStep.ConfirmDeletion))

            sut.runWith(Intent.OnDeleteBackupClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
