package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.google.error.GoogleException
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

internal class SyncWorkFailureTest {

    private val now = Instant.fromEpochSeconds(2_000L)
    private val before = Instant.fromEpochSeconds(1_000L)
    private val file = DriveFile(id = "file", revision = "1")
    private val local = SyncEntry(
        info = OtpInfo(
            id = "local",
            name = "local",
            issuer = "issuer",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(1)),
                period = 30.seconds,
            ),
        ),
        updatedAt = 3L,
    )
    private val unknownTypeBackup =
        """{"formatVersion":1,"accounts":[{"id":"remote","secret":"AAAQE","type":"STEAM",""" +
            """"algorithm":"SHA1","digits":5,"updatedAt":5}],"removed":[]}"""
    private val damagedBackup =
        """{"formatVersion":1,"accounts":[{"id":"remote","secret":"!!!","type":"TOTP",""" +
            """"algorithm":"SHA1","digits":6,"updatedAt":5}],"removed":[]}"""
    private val incompleteBackup =
        """{"formatVersion":1,"accounts":[{"id":"remote","type":"TOTP",""" +
            """"algorithm":"SHA1","digits":6,"updatedAt":5}],"removed":[]}"""
    private val snapshot = SyncSnapshot(entries = emptyList(), removals = emptyList())
    private val notFound = GoogleException.NotFound()
    private val unknown = GoogleException.Unknown()

    @Test
    fun `a backup that disappears before the download turns sync off`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = SyncWork(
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
                    syncPlanner = SyncPlanner(SnapshotMerger()),
                    syncStatusStore = status,
                ),
                syncFailureRecorder = SyncFailureRecorder(
                    syncStatusStore = status,
                    syncSwitch = syncSwitch,
                ),
                syncStatusStore = status,
                syncSwitch = syncSwitch,
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = listOf<SyncError?>(SyncError.BackupDeleted)

            sut.run()
            val actual = syncSwitch.turnOffReasons.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `an unknown failure keeps the last good sync time`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(finds = listOf(Result.failure(unknown))),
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
            val expected = SyncStatus(lastSync = before, error = SyncError.Unknown)

            sut.run()
            val actual = status.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup that is not json is a damaged backup`() =
        runTest {
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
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
            val expected = SyncError.BackupDamaged

            sut.run()
            val actual = status.read().error

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup with an account without a secret is a damaged backup`() =
        runTest {
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(
                            finds = listOf(Result.success(listOf(file))),
                            downloads = listOf(Result.success(incompleteBackup)),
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
            val expected = SyncError.BackupDamaged

            sut.run()
            val actual = status.read().error

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup with an account of an unknown type is not changed`() =
        runTest {
            val status = settingsSyncStatusStore()
            val otpSyncDb = FakeOtpSyncDb(SyncSnapshot(listOf(local), emptyList()))
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success(unknownTypeBackup)),
                saves = listOf(Result.success(file)),
                revisions = listOf(Result.success(file)),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = otpSyncDb,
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
            val expected = listOf(SyncStatus(lastSync = null, error = SyncError.NewerVersion), 0)

            sut.run()
            val actual = listOf(status.read(), drive.updated.size + otpSyncDb.applied.size)

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup with a damaged account is not changed`() =
        runTest {
            val status = settingsSyncStatusStore()
            val otpSyncDb = FakeOtpSyncDb(SyncSnapshot(listOf(local), emptyList()))
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success(damagedBackup)),
                saves = listOf(Result.success(file)),
                revisions = listOf(Result.success(file)),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = otpSyncDb,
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
            val expected = listOf(SyncStatus(lastSync = null, error = SyncError.BackupDamaged), 0)

            sut.run()
            val actual = listOf(status.read(), drive.updated.size + otpSyncDb.applied.size)

            assertEquals(expected, actual)
        }
}
