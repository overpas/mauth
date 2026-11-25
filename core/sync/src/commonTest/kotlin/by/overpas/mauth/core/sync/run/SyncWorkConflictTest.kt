package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.SyncChanges
import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.sync.activation.SyncLock
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupCodec
import by.overpas.mauth.core.sync.backup.DriveBackupMapper
import by.overpas.mauth.core.sync.backup.FakeDriveApi
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.merge.SnapshotMerger
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.settingsSyncStatusStore
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal class SyncWorkConflictTest {

    private val before = Instant.fromEpochSeconds(1_000L)
    private val now = Instant.fromEpochSeconds(2_000L)
    private val file = DriveFile(id = "file", revision = "1")
    private val saved = DriveFile(id = "file", revision = "2")
    private val newer = DriveFile(id = "file", revision = "9")
    private val local = SyncEntry(
        info = OtpInfo(
            id = "local",
            name = "local",
            issuer = "issuer",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(0, 1, 2)),
                period = 30.seconds,
            ),
        ),
        updatedAt = 3L,
    )
    private val remoteBackup =
        """{"formatVersion":1,"accounts":[{"id":"remote","issuer":"issuer",""" +
            """"name":"remote","secret":"AAAQE","type":"TOTP","algorithm":"SHA1","digits":6,""" +
            """"period":30,"updatedAt":5}],"removed":[]}"""

    @Test
    fun `accounts that change in every attempt fail the run`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val drive = FakeDriveApi(
                finds = List(3) { Result.success(listOf(file)) },
                downloads = List(3) { Result.success(remoteBackup) },
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(
                        snapshot = SyncSnapshot(entries = emptyList(), removals = emptyList()),
                        isUnchanged = false,
                    ),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = drive,
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncPlanner = SyncPlanner(SnapshotMerger()),
                    syncStatusStore = status,
                ),
                syncFailureRecorder = SyncFailureRecorder(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = listOf(3, true, SyncStatus(before, SyncError.Conflict))

            val result = sut.run()
            val actual = listOf(drive.downloadCount, result.isFailure, status.read())

            assertEquals(expected, actual)
        }

    @Test
    fun `another writer before the upload makes the run merge again without an upload`() =
        runTest {
            val staleBackup = """{"formatVersion":1,"accounts":[],"removed":[]}"""
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file)), Result.success(listOf(newer))),
                downloads = listOf(Result.success(staleBackup), Result.success(remoteBackup)),
                saves = listOf(Result.success(saved)),
                revisions = listOf(
                    Result.success(newer),
                    Result.success(newer),
                    Result.success(saved),
                ),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(
                        SyncSnapshot(listOf(local.copy(updatedAt = 9L)), emptyList()),
                    ),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = drive,
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncPlanner = SyncPlanner(SnapshotMerger()),
                    syncStatusStore = status,
                ),
                syncFailureRecorder = SyncFailureRecorder(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = listOf(1, true, now)

            sut.run()
            val actual = listOf(
                drive.updated.size,
                """"id":"remote"""" in drive.updated.single(),
                status.read().lastSync,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `another writer after every upload leaves the accounts of the device unchanged`() =
        runTest {
            val status = settingsSyncStatusStore()
            val otpSyncDb = FakeOtpSyncDb(
                SyncSnapshot(listOf(local.copy(updatedAt = 9L)), emptyList()),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = otpSyncDb,
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(
                            finds = List(3) { Result.success(listOf(file)) },
                            downloads = List(3) { Result.success(remoteBackup) },
                            saves = List(3) { Result.success(saved) },
                            revisions = List(3) { listOf(file, newer) }
                                .flatten()
                                .map { Result.success(it) },
                        ),
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncPlanner = SyncPlanner(SnapshotMerger()),
                    syncStatusStore = status,
                ),
                syncFailureRecorder = SyncFailureRecorder(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = emptyList<SyncChanges>()

            sut.run()
            val actual = otpSyncDb.applied

            assertEquals(expected, actual)
        }

    @Test
    fun `an upload with no revision is read again before the sync succeeds`() =
        runTest {
            val status = settingsSyncStatusStore()
            val withoutRevision = DriveFile(id = "file", revision = null)
            val drive = FakeDriveApi(
                saves = listOf(Result.success(withoutRevision)),
                revisions = listOf(Result.success(withoutRevision)),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(SyncSnapshot(listOf(local), emptyList())),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = drive,
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncPlanner = SyncPlanner(SnapshotMerger()),
                    syncStatusStore = status,
                ),
                syncFailureRecorder = SyncFailureRecorder(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = listOf(1, 1, SyncStatus(lastSync = now, error = null))

            sut.run()
            val actual = listOf(drive.created.size, drive.downloadCount, status.read())

            assertEquals(expected, actual)
        }

    @Test
    fun `a sync after a first sync with only conflicts still takes the ids of the backup`() =
        runTest {
            val status = settingsSyncStatusStore()
            val otpSyncDb = FakeOtpSyncDb(
                snapshot = SyncSnapshot(listOf(local), emptyList()),
                isUnchanged = false,
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = otpSyncDb,
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(
                            finds = List(4) { Result.success(listOf(file)) },
                            downloads = List(4) { Result.success(remoteBackup) },
                        ),
                        driveBackupCodec = DriveBackupCodec(
                            jsonCodec = TestJsonCodec(),
                            driveBackupMapper = DriveBackupMapper(),
                        ),
                    ),
                    syncPlanner = SyncPlanner(SnapshotMerger()),
                    syncStatusStore = status,
                ),
                syncFailureRecorder = SyncFailureRecorder(
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = listOf(null, mapOf("local" to "remote"), now)

            sut.run()
            val firstLastSync = status.read().lastSync
            otpSyncDb.isUnchanged = true
            sut.run()
            val actual = listOf(
                firstLastSync,
                otpSyncDb.applied.single().renames,
                status.read().lastSync,
            )

            assertEquals(expected, actual)
        }
}
