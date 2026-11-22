package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncChanges
import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.db.SyncRemoval
import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

internal class SyncMergeTest {

    private val sut = SyncMerge()
    private val first = SyncEntry(
        info = OtpInfo(
            id = "first",
            name = "first",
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
    private val second = SyncEntry(
        info = OtpInfo(
            id = "second",
            name = "second",
            issuer = "issuer",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(2)),
                period = 30.seconds,
            ),
        ),
        updatedAt = 4L,
    )
    private val counted = SyncEntry(
        info = OtpInfo(
            id = "counted",
            name = "counted",
            issuer = "issuer",
            config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(3)),
                counter = 5L,
            ),
        ),
        updatedAt = 3L,
    )
    private val empty = SyncSnapshot(entries = emptyList(), removals = emptyList())

    @Test
    fun `accounts that are new on a side are united`() {
        val local = SyncSnapshot(listOf(first), emptyList())
        val remote = SyncSnapshot(listOf(second), emptyList())
        val expected = listOf(
            setOf(first, second),
            SyncChanges(
                upsert = listOf(second),
                deleteIds = emptyList(),
                removals = emptyList(),
                renames = emptyMap(),
            ),
            true,
        )

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = listOf(result.merged.entries.toSet(), result.changes, result.isUploadNeeded)

        assertEquals(expected, actual)
    }

    @Test
    fun `a first sync takes the backup id for an account with the same secret`() {
        val duplicate = first.copy(info = first.info.copy(id = "copy-id"), updatedAt = 1L)
        val local = SyncSnapshot(listOf(first), emptyList())
        val remote = SyncSnapshot(listOf(duplicate), emptyList())
        val expected = listOf(
            listOf(first.copy(info = first.info.copy(id = "copy-id"))),
            mapOf("first" to "copy-id"),
        )

        val result = sut.merge(local = local, remote = remote, adoptsIds = true)
        val actual = listOf(result.merged.entries, result.changes.renames)

        assertEquals(expected, actual)
    }

    @Test
    fun `a later sync keeps both accounts with the same secret`() {
        val duplicate = first.copy(info = first.info.copy(id = "copy-id"))
        val local = SyncSnapshot(listOf(first), emptyList())
        val remote = SyncSnapshot(listOf(duplicate), emptyList())
        val expected = setOf("first", "copy-id")

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = result.merged.entries.map { it.info.id }.toSet()

        assertEquals(expected, actual)
    }

    @Test
    fun `the later change wins`() {
        val changed = first.copy(info = first.info.copy(name = "changed"), updatedAt = 9L)
        val local = SyncSnapshot(listOf(first), emptyList())
        val remote = SyncSnapshot(listOf(changed), emptyList())
        val expected = listOf(listOf(changed), listOf(changed), false)

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = listOf(result.merged.entries, result.changes.upsert, result.isUploadNeeded)

        assertEquals(expected, actual)
    }

    @Test
    fun `a removal after a change removes the account`() {
        val local = SyncSnapshot(listOf(first), emptyList())
        val remote = SyncSnapshot(emptyList(), listOf(SyncRemoval("first", 8L)))
        val expected = listOf(
            emptyList<SyncEntry>(),
            SyncChanges(
                upsert = emptyList(),
                deleteIds = listOf("first"),
                removals = listOf(SyncRemoval("first", 8L)),
                renames = emptyMap(),
            ),
            false,
        )

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = listOf(result.merged.entries, result.changes, result.isUploadNeeded)

        assertEquals(expected, actual)
    }

    @Test
    fun `a change after a removal keeps the account`() {
        val local = SyncSnapshot(listOf(first.copy(updatedAt = 12L)), emptyList())
        val remote = SyncSnapshot(emptyList(), listOf(SyncRemoval("first", 8L)))
        val expected = listOf(listOf(first.copy(updatedAt = 12L)), emptyList<SyncRemoval>(), true)

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = listOf(result.merged.entries, result.merged.removals, result.isUploadNeeded)

        assertEquals(expected, actual)
    }

    @Test
    fun `a removal on this device is sent to the backup`() {
        val local = SyncSnapshot(emptyList(), listOf(SyncRemoval("first", 8L)))
        val remote = SyncSnapshot(listOf(first), emptyList())
        val expected = listOf(emptyList<SyncEntry>(), listOf(SyncRemoval("first", 8L)), true)

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = listOf(result.merged.entries, result.merged.removals, result.isUploadNeeded)

        assertEquals(expected, actual)
    }

    @Test
    fun `the counter is the higher one`() {
        val localCounted = counted.copy(
            info = counted.info.copy(
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(3)),
                    counter = 7L,
                ),
            ),
            updatedAt = 10L,
        )
        val remoteCounted = counted.copy(
            info = counted.info.copy(
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(3)),
                    counter = 9L,
                ),
            ),
            updatedAt = 5L,
        )
        val local = SyncSnapshot(listOf(localCounted), emptyList())
        val remote = SyncSnapshot(listOf(remoteCounted), emptyList())
        val expected = 9L to 10L

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val merged = result.merged.entries.single()
        val actual = (merged.info.config as HotpConfig).counter to merged.updatedAt

        assertEquals(expected, actual)
    }

    @Test
    fun `usage counts alone change nothing`() {
        val used = first.copy(info = first.info.copy(usageCount = 4L))
        val local = SyncSnapshot(listOf(used), emptyList())
        val remote = SyncSnapshot(listOf(first), emptyList())
        val expected = listOf(emptyList<SyncEntry>(), false)

        val result = sut.merge(local = local, remote = remote, adoptsIds = false)
        val actual = listOf(result.changes.upsert, result.isUploadNeeded)

        assertEquals(expected, actual)
    }

    @Test
    fun `an empty backup gets the accounts of the device`() {
        val local = SyncSnapshot(listOf(first), emptyList())
        val expected = listOf(listOf(first), true)

        val result = sut.merge(local = local, remote = empty, adoptsIds = true)
        val actual = listOf(result.merged.entries, result.isUploadNeeded)

        assertEquals(expected, actual)
    }
}
