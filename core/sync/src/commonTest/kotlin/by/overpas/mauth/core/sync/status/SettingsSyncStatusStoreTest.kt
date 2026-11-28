package by.overpas.mauth.core.sync.status

import by.overpas.mauth.core.sync.error.SyncError
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class SettingsSyncStatusStoreTest {

    private val time = Instant.fromEpochMilliseconds(5_000L)
    private val settings = MapSettings()

    @Test
    fun `a new store has no sync and no error`() =
        runTest {
            val sut = settingsSyncStatusStore(settings)
            val expected = SyncStatus(lastSync = null, error = null)

            val actual = sut.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a success is kept and read again`() =
        runTest {
            val sut = settingsSyncStatusStore(settings)
            val expected = SyncStatus(lastSync = time, error = null)

            sut.recordSuccess(time)
            val actual = settingsSyncStatusStore(settings).read()

            assertEquals(expected, actual)
        }

    @Test
    fun `an error keeps the last good sync`() =
        runTest {
            settingsSyncStatusStore(settings).recordSuccess(time)
            val sut = settingsSyncStatusStore(settings)
            val expected = SyncStatus(lastSync = time, error = SyncError.StorageFull)

            sut.recordError(SyncError.StorageFull)
            val actual = sut.read() to settingsSyncStatusStore(settings).read()

            assertEquals(expected to expected, actual)
        }

    @Test
    fun `a damaged backup is kept and read again`() =
        runTest {
            val sut = settingsSyncStatusStore(settings)
            val expected = SyncStatus(lastSync = null, error = SyncError.BackupDamaged)

            sut.recordError(SyncError.BackupDamaged)
            val actual = settingsSyncStatusStore(settings).read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a success clears the error`() =
        runTest {
            val sut = settingsSyncStatusStore(settings)
            sut.recordError(SyncError.NoConnection)
            val expected = SyncStatus(lastSync = time, error = null)

            sut.recordSuccess(time)
            val actual = sut.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a stored error that this version does not know is no error`() =
        runTest {
            settings.putString("sync_error", "ErrorOfAnotherVersion")
            val sut = settingsSyncStatusStore(settings)
            val expected = SyncStatus(lastSync = null, error = null)

            val actual = sut.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `clear error keeps the last good sync`() =
        runTest {
            val sut = settingsSyncStatusStore(settings)
            sut.recordSuccess(time)
            sut.recordError(SyncError.NoAccess)
            val expected = SyncStatus(lastSync = time, error = null)

            sut.clearError()
            val actual = settingsSyncStatusStore(settings).read()

            assertEquals(expected, actual)
        }

    @Test
    fun `clear forgets the sync and the error`() =
        runTest {
            val sut = settingsSyncStatusStore(settings)
            sut.recordSuccess(time)
            sut.recordError(SyncError.NoAccess)
            val expected = SyncStatus(lastSync = null, error = null)

            sut.clear()
            val actual = settingsSyncStatusStore(settings).read()

            assertEquals(expected, actual)
        }
}
