package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupCodec
import by.overpas.mauth.core.sync.backup.DriveBackupMapper
import by.overpas.mauth.core.sync.backup.FakeDriveApi
import by.overpas.mauth.core.sync.backup.TestJsonCodec
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.merge.SyncMerge
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.settingsSyncStatusStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class SyncRunFailureTest {

    private val now = Instant.fromEpochSeconds(2_000L)
    private val before = Instant.fromEpochSeconds(1_000L)
    private val file = DriveFile(id = "file", version = "1")
    private val snapshot = SyncSnapshot(entries = emptyList(), removals = emptyList())
    private val notFound = GoogleException.NotFound()
    private val unknown = GoogleException.Unknown()

    @Test
    fun `a backup that disappears before the download turns sync off`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = SyncRun(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(
                            finds = listOf(Result.success(listOf(file))),
                            downloads = listOf(Result.failure(notFound)),
                        ),
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncScenarioPlanner = SyncScenarioPlanner(SyncMerge()),
                    syncStatusStore = status,
                ),
                syncFailureHandler = SyncFailureHandler(
                    syncStatusStore = status,
                    syncSwitch = syncSwitch,
                ),
                syncStatusStore = status,
                syncSwitch = syncSwitch,
                currentTime = { now },
            )
            val expected = listOf(1, SyncError.BackupDeleted)

            sut.run()
            val actual = listOf(syncSwitch.turnOffCount, status.read().error)

            assertEquals(expected, actual)
        }

    @Test
    fun `an unknown failure keeps the last good sync time`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val sut = SyncRun(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(finds = listOf(Result.failure(unknown))),
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncScenarioPlanner = SyncScenarioPlanner(SyncMerge()),
                    syncStatusStore = status,
                ),
                syncFailureHandler = SyncFailureHandler(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = SyncStatus(lastSync = before, error = SyncError.Unknown)

            sut.run()
            val actual = status.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup that is not json is an unknown failure`() =
        runTest {
            val status = settingsSyncStatusStore()
            val sut = SyncRun(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(
                            finds = listOf(Result.success(listOf(file))),
                            downloads = listOf(Result.success("{not json")),
                        ),
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncScenarioPlanner = SyncScenarioPlanner(SyncMerge()),
                    syncStatusStore = status,
                ),
                syncFailureHandler = SyncFailureHandler(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = SyncError.Unknown

            sut.run()
            val actual = status.read().error

            assertEquals(expected, actual)
        }
}
