package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.toSyncError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

internal class DriveBackupMapperTest {

    private val sut = DriveBackupMapper()

    @Test
    fun `a time based account is copied with its base32 secret`() {
        val entry = SyncEntry(
            info = OtpInfo(
                id = "id",
                name = "name",
                issuer = "issuer",
                note = "note",
                usageCount = 5L,
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA256,
                    digits = 8,
                    secret = Secret(byteArrayOf(0, 1, 2)),
                    period = 60.seconds,
                ),
            ),
            updatedAt = 12L,
        )
        val expected = DriveBackupAccount(
            id = "id",
            issuer = "issuer",
            name = "name",
            secret = "AAAQE",
            type = "TOTP",
            algorithm = "SHA256",
            digits = 8,
            period = 60L,
            counter = null,
            note = "note",
            updatedAt = 12L,
        )

        val actual = sut.mapToRemote(entry)

        assertEquals(expected, actual)
    }

    @Test
    fun `a counter based account is read back from the backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "HOTP",
            algorithm = "SHA1",
            digits = 6,
            counter = 7L,
            updatedAt = 12L,
        )
        val expected = SyncEntry(
            info = OtpInfo(
                id = "id",
                name = null,
                issuer = null,
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(0, 1, 2)),
                    counter = 7L,
                ),
            ),
            updatedAt = 12L,
        )

        val actual = sut.mapToLocal(account).getOrNull()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with an unknown algorithm is of a newer version`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "TOTP",
            algorithm = "MD5",
            digits = 6,
            updatedAt = 1L,
        )
        val expected = SyncError.NewerVersion

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account of an unknown type is of a newer version`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "STEAM",
            algorithm = "SHA1",
            digits = 5,
            updatedAt = 1L,
        )
        val expected = SyncError.NewerVersion

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with a broken secret is a damaged backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "!!!",
            type = "TOTP",
            algorithm = "SHA1",
            digits = 6,
            updatedAt = 1L,
        )
        val expected = SyncError.BackupDamaged

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with an empty secret is a damaged backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "",
            type = "TOTP",
            algorithm = "SHA1",
            digits = 6,
            updatedAt = 1L,
        )
        val expected = SyncError.BackupDamaged

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with no digits is a damaged backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "TOTP",
            algorithm = "SHA1",
            digits = 0,
            updatedAt = 1L,
        )
        val expected = SyncError.BackupDamaged

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with too many digits is a damaged backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "TOTP",
            algorithm = "SHA1",
            digits = 11,
            updatedAt = 1L,
        )
        val expected = SyncError.BackupDamaged

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with no period is a damaged backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "TOTP",
            algorithm = "SHA1",
            digits = 6,
            period = 0L,
            updatedAt = 1L,
        )
        val expected = SyncError.BackupDamaged

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account with a negative counter is a damaged backup`() {
        val account = DriveBackupAccount(
            id = "id",
            secret = "AAAQE",
            type = "HOTP",
            algorithm = "SHA1",
            digits = 6,
            counter = -1L,
            updatedAt = 1L,
        )
        val expected = SyncError.BackupDamaged

        val actual = sut.mapToLocal(account).exceptionOrNull()?.toSyncError()

        assertEquals(expected, actual)
    }
}
