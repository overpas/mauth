package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class SyncSettingsStoreTest {

    private val sut = SyncSettingsStore.reducer

    @Test
    fun `a failed deletion is an error of the open step`() {
        val state = State(turnOffStep = TurnOffStep.ConfirmDeletion)
        val expected = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeletionFailed = true)

        val actual = state.sut(Message.DeletionFailed)

        assertEquals(expected, actual)
    }

    @Test
    fun `another try clears the error of the deletion`() {
        val state = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeletionFailed = true)
        val expected = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeleting = true)

        val actual = state.sut(Message.DeletingChanged(isDeleting = true))

        assertEquals(expected, actual)
    }

    @Test
    fun `a closed step clears the error of the deletion`() {
        val state = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeletionFailed = true)
        val expected = State()

        val actual = state.sut(Message.TurnOffStepChanged(null))

        assertEquals(expected, actual)
    }
}
