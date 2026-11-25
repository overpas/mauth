package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.OtpSyncDb
import by.overpas.mauth.core.db.sync.SyncChanges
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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal class SyncWorkTest {

    private val now = Instant.fromEpochSeconds(2_000L)
    private val before = Instant.fromEpochSeconds(1_000L)
    private val file = DriveFile(id = "file", revision = "1")
    private val saved = DriveFile(id = "file", revision = "2")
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
    private val snapshot = SyncSnapshot(entries = listOf(local), removals = emptyList())
    private val emptyBackup = """{"formatVersion":1,"accounts":[],"removed":[]}"""
    private val remoteBackup =
        """{"formatVersion":1,"accounts":[{"id":"remote","issuer":"issuer",""" +
            """"name":"remote","secret":"AAAQE","type":"TOTP","algorithm":"SHA1","digits":6,""" +
            """"period":30,"updatedAt":5}],"removed":[]}"""
    private val noConnection = GoogleException.NoConnection()
    private val noAccess = GoogleException.NoAccess()
    private val storageFull = GoogleException.StorageFull()

    @Test
    fun `no backup and never synced creates the backup with the accounts of the device`() =
        runTest {
            val drive = FakeDriveApi(
                finds = listOf(Result.success(emptyList())),
                saves = listOf(Result.success(file)),
                revisions = listOf(Result.success(file)),
            )
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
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
                drive.created.size,
                """"id":"local"""" in drive.created.single(),
                status.read().lastSync,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `two runs at the same time create one backup`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(emptyList())),
                saves = listOf(Result.success(file)),
                revisions = listOf(Result.success(file)),
            )
            val status = settingsSyncStatusStore()
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = object : OtpSyncDb {
                        override suspend fun snapshot(): SyncSnapshot {
                            gate.await()
                            return snapshot
                        }

                        override suspend fun apply(
                            base: SyncSnapshot,
                            changes: SyncChanges,
                        ) =
                            true

                        override suspend fun forgetRemovals() =
                            Unit
                    },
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
                    syncSwitch = syncSwitch,
                ),
                syncStatusStore = status,
                syncSwitch = syncSwitch,
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = listOf(1, 0, null)

            val runs = List(2) { launch(start = CoroutineStart.UNDISPATCHED) { sut.run() } }
            gate.complete(Unit)
            runs.joinAll()
            val actual = listOf(drive.created.size, drive.updated.size, status.read().error)

            assertEquals(expected, actual)
        }

    @Test
    fun `an empty device makes an empty backup`() =
        runTest {
            val drive = FakeDriveApi(
                finds = listOf(Result.success(emptyList())),
                saves = listOf(Result.success(file)),
                revisions = listOf(Result.success(file)),
            )
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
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
            val expected = listOf(emptyBackup)

            sut.run()
            val actual = drive.created

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup that is gone after a sync turns sync off`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val otpSyncDb = FakeOtpSyncDb(snapshot)
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = otpSyncDb,
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(finds = listOf(Result.success(emptyList()))),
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
            val expected = listOf<SyncError?>(SyncError.BackupDeleted) to emptyList<SyncChanges>()

            sut.run()
            val actual = syncSwitch.turnOffReasons.toList() to otpSyncDb.applied

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup of a newer version stops the sync`() =
        runTest {
            val status = settingsSyncStatusStore()
            val otpSyncDb = FakeOtpSyncDb(snapshot)
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success("""{"formatVersion":2,"accounts":[]}""")),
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
            val expected = listOf<Any?>(SyncError.NewerVersion, null, 0)

            sut.run()
            val actual = listOf(
                status.read().error,
                status.read().lastSync,
                otpSyncDb.applied.size + drive.updated.size,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `no connection keeps the last good sync time`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(finds = listOf(Result.failure(noConnection))),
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
            val expected = SyncStatus(lastSync = before, error = SyncError.NoConnection)

            sut.run()
            val actual = status.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `no access stores the access error`() =
        runTest {
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(finds = listOf(Result.failure(noAccess))),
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
            val expected = SyncError.NoAccess

            sut.run()
            val actual = status.read().error

            assertEquals(expected, actual)
        }

    @Test
    fun `a full storage stores the storage error`() =
        runTest {
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success(emptyBackup)),
                saves = listOf(Result.failure(storageFull)),
                revisions = listOf(Result.success(file)),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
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
            val expected = SyncError.StorageFull

            sut.run()
            val actual = status.read().error

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed upload leaves the accounts of the device unchanged`() =
        runTest {
            val otpSyncDb = FakeOtpSyncDb(snapshot)
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success(remoteBackup)),
                saves = listOf(Result.failure(noConnection)),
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
            val expected = emptyList<SyncChanges>()

            sut.run()
            val actual = otpSyncDb.applied

            assertEquals(expected, actual)
        }

    @Test
    fun `accounts of the backup are applied to the device after the upload`() =
        runTest {
            val otpSyncDb = FakeOtpSyncDb(snapshot)
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success(remoteBackup)),
                saves = listOf(Result.success(saved)),
                revisions = listOf(Result.success(file), Result.success(saved)),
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
            val expected = listOf(listOf("remote"), 1)

            sut.run()
            val actual = listOf(
                otpSyncDb.applied.single().upsert.map { it.info.id },
                drive.updated.size,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup with nothing new is not uploaded`() =
        runTest {
            val otpSyncDb = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList()))
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file))),
                downloads = listOf(Result.success(emptyBackup)),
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
            val expected = listOf(0, now)

            sut.run()
            val actual = listOf(drive.updated.size, status.read().lastSync)

            assertEquals(expected, actual)
        }

    @Test
    fun `another writer after the upload makes the run merge again`() =
        runTest {
            val status = settingsSyncStatusStore()
            val newer = DriveFile(id = "file", revision = "3")
            val drive = FakeDriveApi(
                finds = listOf(Result.success(listOf(file)), Result.success(listOf(newer))),
                downloads = listOf(Result.success(emptyBackup), Result.success(emptyBackup)),
                saves = listOf(Result.success(saved), Result.success(saved)),
                revisions = listOf(
                    Result.success(file),
                    Result.success(newer),
                    Result.success(newer),
                    Result.success(saved),
                ),
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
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
            val expected = listOf(2, now)

            sut.run()
            val actual = listOf(drive.downloadCount, status.read().lastSync)

            assertEquals(expected, actual)
        }

    @Test
    fun `the run merges at most three times`() =
        runTest {
            val status = settingsSyncStatusStore()
            val newer = DriveFile(id = "file", revision = "9")
            val drive = FakeDriveApi(
                finds = List(3) { Result.success(listOf(file)) },
                downloads = List(3) { Result.success(emptyBackup) },
                saves = List(3) { Result.success(saved) },
                revisions = List(3) { listOf(file, newer) }.flatten().map { Result.success(it) },
            )
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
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
            val expected = listOf(3, null, SyncError.Conflict)

            sut.run()
            val actual = listOf(
                drive.downloadCount,
                status.read().lastSync,
                status.read().error,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a local change during the sync reads the backup again`() =
        runTest {
            val status = settingsSyncStatusStore()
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
            val expected = 3

            sut.run()
            val actual = drive.downloadCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the run is enabled while sync is on`() =
        runTest {
            val status = settingsSyncStatusStore()
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
                    driveBackupRepository = DefaultDriveBackupRepository(
                        driveApi = FakeDriveApi(),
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

            val isEnabled = sut.isEnabled()

            assertTrue(isEnabled)
        }

    @Test
    fun `a run with no signed in account does nothing`() =
        runTest {
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi()
            val sut = SyncWork(
                syncAttempt = SyncAttempt(
                    otpSyncDb = FakeOtpSyncDb(snapshot),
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
                    syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                ),
                syncStatusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                syncLock = SyncLock(),
                currentTime = { now },
            )
            val expected = SyncStatus(lastSync = null, error = null)

            sut.run()
            val actual = status.read()

            assertEquals(expected, actual)
        }
}
