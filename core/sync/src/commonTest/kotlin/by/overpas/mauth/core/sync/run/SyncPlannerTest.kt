package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.sync.backup.DriveBackup
import by.overpas.mauth.core.sync.merge.SnapshotMerger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds

internal class SyncPlannerTest {

    private val sut = SyncPlanner(SnapshotMerger())
    private val file = DriveFile(id = "file", revision = "1")
    private val local = SyncSnapshot(
        entries = listOf(
            SyncEntry(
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
            ),
        ),
        removals = emptyList(),
    )

    @Test
    fun `no backup after an earlier sync means the backup was deleted`() {
        val expected = SyncPlan.BackupDeleted

        val actual = sut.plan(local = local, backup = null, hasSynced = true)

        assertEquals(expected, actual)
    }

    @Test
    fun `no backup before any sync uploads the accounts of the device`() {
        val expected = local.entries

        val actual = sut.plan(local = local, backup = null, hasSynced = false)

        assertEquals(expected, assertIs<SyncPlan.FirstUpload>(actual).result.merged.entries)
    }

    @Test
    fun `a backup with the same accounts only updates the device`() {
        val backup = DriveBackup(file = file, snapshot = local)

        val actual = sut.plan(local = local, backup = backup, hasSynced = true)

        assertIs<SyncPlan.DeviceUpdate>(actual)
    }

    @Test
    fun `a backup with fewer accounts is uploaded to its file`() {
        val backup = DriveBackup(
            file = file,
            snapshot = SyncSnapshot(entries = emptyList(), removals = emptyList()),
        )
        val expected = file

        val actual = sut.plan(local = local, backup = backup, hasSynced = true)

        assertEquals(expected, assertIs<SyncPlan.Upload>(actual).file)
    }
}
