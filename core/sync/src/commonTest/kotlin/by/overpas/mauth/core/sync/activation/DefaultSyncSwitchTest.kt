package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.settingsSyncStatusStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class DefaultSyncSwitchTest {

    private val account = GoogleAccount("user@example.com")

    @Test
    fun `turn on saves the account and clears an old status`() =
        runTest {
            val googleAccountStore = FakeGoogleAccountStore()
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordError(SyncError.BackupDeleted)
            val sut = DefaultSyncSwitch(
                googleAccountStore = googleAccountStore,
                googleSession = FakeGoogleSession(),
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = listOf(account, SyncStatus(null, null), true)

            sut.turnOn(account)
            val actual = listOf(googleAccountStore.read(), syncStatusStore.read(), sut.isOn())

            assertEquals(expected, actual)
        }

    @Test
    fun `turn on with the same account keeps the last sync and clears the error`() =
        runTest {
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            syncStatusStore.recordError(SyncError.NoAccess)
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(account),
                googleSession = FakeGoogleSession(),
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = SyncStatus(lastSync = Instant.fromEpochSeconds(1L), error = null)

            sut.turnOn(account)
            val actual = syncStatusStore.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `turn on with another account clears the last sync and the error`() =
        runTest {
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            syncStatusStore.recordError(SyncError.NoAccess)
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(account),
                googleSession = FakeGoogleSession(),
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = SyncStatus(lastSync = null, error = null)

            sut.turnOn(GoogleAccount("other@example.com"))
            val actual = syncStatusStore.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `turn on after a turn off with the same account has no last sync`() =
        runTest {
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            syncStatusStore.recordError(SyncError.NoAccess)
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(account),
                googleSession = FakeGoogleSession(),
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = SyncStatus(lastSync = null, error = null)

            sut.turnOff()
            sut.turnOn(account)
            val actual = syncStatusStore.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `turn off forgets the token the account and the status`() =
        runTest {
            val googleAccountStore = FakeGoogleAccountStore(account)
            val googleSession = FakeGoogleSession()
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            val sut = DefaultSyncSwitch(
                googleAccountStore = googleAccountStore,
                googleSession = googleSession,
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = listOf(null, listOf(account), SyncStatus(null, null), false)

            sut.turnOff()
            val actual = listOf(
                googleAccountStore.read(),
                googleSession.ended.toList(),
                syncStatusStore.read(),
                sut.isOn(),
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `turn off with a reason keeps the reason as the error`() =
        runTest {
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(account),
                googleSession = FakeGoogleSession(),
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = SyncStatus(lastSync = null, error = SyncError.BackupDeleted)

            sut.turnOff(SyncError.BackupDeleted)
            val actual = syncStatusStore.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `turn on schedules the sync work periodically`() =
        runTest {
            val scheduler = FakeWorkScheduler()
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(),
                googleSession = FakeGoogleSession(),
                syncStatusStore = settingsSyncStatusStore(),
                workScheduler = lazyOf(scheduler),
            )
            val expected = listOf("by.overpas.mauth.sync")

            sut.turnOn(account)
            val actual = scheduler.scheduled

            assertEquals(expected, actual)
        }

    @Test
    fun `turn off cancels the sync work`() =
        runTest {
            val scheduler = FakeWorkScheduler()
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(account),
                googleSession = FakeGoogleSession(),
                syncStatusStore = settingsSyncStatusStore(),
                workScheduler = lazyOf(scheduler),
            )
            val expected = listOf("by.overpas.mauth.sync")

            sut.turnOff()
            val actual = scheduler.cancelled

            assertEquals(expected, actual)
        }
}
