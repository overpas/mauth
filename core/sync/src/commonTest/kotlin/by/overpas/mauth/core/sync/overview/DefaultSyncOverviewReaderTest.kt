package by.overpas.mauth.core.sync.overview

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.activation.FakeGoogleAccountStore
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.settingsSyncStatusStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class DefaultSyncOverviewReaderTest {

    @Test
    fun `the saved account and the status are read`() =
        runTest {
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            val sut = DefaultSyncOverviewReader(
                googleAccountStore = FakeGoogleAccountStore(GoogleAccount("user@example.com")),
                syncStatusStore = syncStatusStore,
            )
            val expected = SyncOverview(
                account = GoogleAccount("user@example.com"),
                status = SyncStatus(lastSync = Instant.fromEpochSeconds(1L), error = null),
            )

            val actual = sut.read()

            assertEquals(expected, actual)
        }
}
