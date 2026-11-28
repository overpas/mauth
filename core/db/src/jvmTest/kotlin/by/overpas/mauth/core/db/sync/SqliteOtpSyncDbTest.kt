package by.overpas.mauth.core.db.sync

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntriesQueries
import by.overpas.mauth.core.db.OtpEntryMapper
import by.overpas.mauth.core.db.SqliteOtpDb
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.File
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class SqliteOtpSyncDbTest {

    private val testDbFileName = "sync-test.db"
    private val sqlDriver = JdbcSqliteDriver(
        url = "jdbc:sqlite:$testDbFileName",
        properties = Properties(),
        schema = OtpEntriesDatabase.Schema,
    )
    private val queries = OtpEntriesQueries(sqlDriver)
    private val testDispatcher = UnconfinedTestDispatcher()
    private val otpDb = SqliteOtpDb(
        otpEntriesQueries = { queries },
        mapper = OtpEntryMapper(),
        ioDispatcher = testDispatcher,
        computationDispatcher = testDispatcher,
        currentTime = { Instant.fromEpochMilliseconds(1_000L) },
    )

    private val sut = SqliteOtpSyncDb(
        otpEntriesQueries = { queries },
        otpEntryMapper = OtpEntryMapper(),
        ioDispatcher = testDispatcher,
    )

    @Test
    fun `snapshot holds entries with updated at and removals`() =
        runTest(testDispatcher) {
            val kept = OtpInfo(
                id = "kept",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "kept",
                issuer = "issuer",
            )
            val removed = kept.copy(id = "removed", config = kept.config)
            val expected = SyncSnapshot(
                entries = listOf(SyncEntry(kept, 1_000L)),
                removals = listOf(SyncRemoval("removed", 1_000L)),
            )
            otpDb.insert(kept)
            otpDb.insert(removed)
            otpDb.delete("removed")

            val actual = sut.snapshot()

            assertEquals(expected, actual)
        }

    @Test
    fun `forgotten removals leave the entries`() =
        runTest(testDispatcher) {
            val kept = OtpInfo(
                id = "kept",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "kept",
                issuer = "issuer",
            )
            val expected = SyncSnapshot(
                entries = listOf(SyncEntry(kept, 1_000L)),
                removals = emptyList(),
            )
            otpDb.insert(kept)
            otpDb.insert(kept.copy(id = "removed"))
            otpDb.delete("removed")

            sut.forgetRemovals()
            val actual = sut.snapshot()

            assertEquals(expected, actual)
        }

    @Test
    fun `apply inserts and updates entries with the given timestamps`() =
        runTest(testDispatcher) {
            val local = OtpInfo(
                id = "local",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "local",
                issuer = "issuer",
            )
            val changed = local.copy(name = "changed")
            val added = OtpInfo(
                id = "added",
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA256,
                    digits = 8,
                    secret = Secret(byteArrayOf(2)),
                    counter = 5L,
                ),
                name = "added",
                issuer = "issuer",
                note = "note",
            )
            val expected = listOf(SyncEntry(changed, 7L), SyncEntry(added, 9L))
            otpDb.insert(local)

            sut.apply(
                base = sut.snapshot(),
                changes = SyncChanges(
                    upsert = listOf(SyncEntry(changed, 7L), SyncEntry(added, 9L)),
                    deleteIds = emptyList(),
                    removals = emptyList(),
                    renames = emptyMap(),
                ),
            )
            val actual = sut.snapshot().entries.sortedBy { it.updatedAt }

            assertEquals(expected, actual)
        }

    @Test
    fun `apply keeps the usage count of an updated entry`() =
        runTest(testDispatcher) {
            val local = OtpInfo(
                id = "local",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "local",
                issuer = "issuer",
                usageCount = 4L,
            )
            val expected = 4L
            otpDb.insert(local)

            sut.apply(
                base = sut.snapshot(),
                changes = SyncChanges(
                    upsert = listOf(SyncEntry(local.copy(name = "changed", usageCount = 0L), 7L)),
                    deleteIds = emptyList(),
                    removals = emptyList(),
                    renames = emptyMap(),
                ),
            )
            val actual = otpDb.getAll().single().usageCount

            assertEquals(expected, actual)
        }

    @Test
    fun `apply of a rename keeps the usage count`() =
        runTest(testDispatcher) {
            val local = OtpInfo(
                id = "old",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "local",
                issuer = "issuer",
                usageCount = 15L,
            )
            val expected = listOf("new" to 15L)
            otpDb.insert(local)

            sut.apply(
                base = sut.snapshot(),
                changes = SyncChanges(
                    upsert = listOf(SyncEntry(local.copy(id = "new"), 7L)),
                    deleteIds = emptyList(),
                    removals = emptyList(),
                    renames = mapOf("old" to "new"),
                ),
            )
            val actual = otpDb.getAll().map { it.id to it.usageCount }

            assertEquals(expected, actual)
        }

    @Test
    fun `apply deletes entries and stores removals with the given timestamps`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "gone",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = SyncSnapshot(
                entries = emptyList(),
                removals = listOf(SyncRemoval("gone", 11L)),
            )
            otpDb.insert(entry)

            sut.apply(
                base = sut.snapshot(),
                changes = SyncChanges(
                    upsert = emptyList(),
                    deleteIds = listOf("gone"),
                    removals = listOf(SyncRemoval("gone", 11L)),
                    renames = emptyMap(),
                ),
            )
            val actual = sut.snapshot()

            assertEquals(expected, actual)
        }

    @Test
    fun `apply of an entry forgets its removal`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "back",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = SyncSnapshot(
                entries = listOf(SyncEntry(entry, 20L)),
                removals = emptyList(),
            )
            otpDb.insert(entry)
            otpDb.delete("back")

            sut.apply(
                base = sut.snapshot(),
                changes = SyncChanges(
                    upsert = listOf(SyncEntry(entry, 20L)),
                    deleteIds = emptyList(),
                    removals = emptyList(),
                    renames = emptyMap(),
                ),
            )
            val actual = sut.snapshot()

            assertEquals(expected, actual)
        }

    @Test
    fun `apply writes nothing when an entry is removed after the snapshot`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "removed",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = SyncSnapshot(
                entries = emptyList(),
                removals = listOf(SyncRemoval("removed", 1_000L)),
            )
            otpDb.insert(entry)
            val base = sut.snapshot()
            otpDb.delete("removed")

            sut.apply(
                base = base,
                changes = SyncChanges(
                    upsert = listOf(SyncEntry(entry.copy(name = "changed"), 20L)),
                    deleteIds = emptyList(),
                    removals = emptyList(),
                    renames = emptyMap(),
                ),
            )
            val actual = sut.snapshot()

            assertEquals(expected, actual)
        }

    @AfterTest
    fun tearDown() {
        File(testDbFileName)
            .takeIf(File::exists)
            ?.delete()
    }
}
