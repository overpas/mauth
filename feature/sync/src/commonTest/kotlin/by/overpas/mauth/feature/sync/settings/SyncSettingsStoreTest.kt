package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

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

    @Test
    fun `a loaded overview is kept with the time of its reading`() {
        val overview = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = null),
        )
        val readAt = Instant.fromEpochSeconds(1_800_000_000L)
        val expected = State(overview = overview, readAt = readAt)

        val actual = State().sut(Message.OverviewLoaded(overview = overview, readAt = readAt))

        assertEquals(expected, actual)
    }
}
