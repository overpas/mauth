package by.overpas.mauth.core.sync

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class SettingsSyncStatusStoreTest {

    private val time = Instant.fromEpochMilliseconds(5_000L)

    @Test
    fun `a new store has no sync and no error`() {
        val sut = SettingsSyncStatusStore(MapSettings())
        val expected = SyncStatus(lastSync = null, error = null)

        val actual = sut.status.value

        assertEquals(expected, actual)
    }

    @Test
    fun `a success is kept and read again`() {
        val settings = MapSettings()
        val sut = SettingsSyncStatusStore(settings)
        val expected = SyncStatus(lastSync = time, error = null)

        sut.recordSuccess(time)
        val actual = SettingsSyncStatusStore(settings).status.value

        assertEquals(expected, actual)
    }

    @Test
    fun `an error keeps the last good sync`() {
        val settings = MapSettings()
        val sut = SettingsSyncStatusStore(settings)
        sut.recordSuccess(time)
        val expected = SyncStatus(lastSync = time, error = SyncError.StorageFull)

        sut.recordError(SyncError.StorageFull)
        val actual = SettingsSyncStatusStore(settings).status.value

        assertEquals(expected, actual)
    }

    @Test
    fun `a success clears the error`() {
        val sut = SettingsSyncStatusStore(MapSettings())
        sut.recordError(SyncError.NoConnection)
        val expected = SyncStatus(lastSync = time, error = null)

        sut.recordSuccess(time)
        val actual = sut.status.value

        assertEquals(expected, actual)
    }

    @Test
    fun `clear forgets the sync and the error`() {
        val settings = MapSettings()
        val sut = SettingsSyncStatusStore(settings).apply {
            recordSuccess(time)
            recordError(SyncError.NoAccess)
        }
        val expected = SyncStatus(lastSync = null, error = null)

        sut.clear()
        val actual = SettingsSyncStatusStore(settings).status.value

        assertEquals(expected, actual)
    }
}
