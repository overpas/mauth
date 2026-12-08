package by.overpas.mauth.core.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.test.assertOn
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.File
import java.util.Properties
import java.util.concurrent.atomic.AtomicLong
import kotlin.test.AfterTest
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

class SqliteOtpDbTest {

    private val testDbFileName = "test.db"
    private val sqlDriver = JdbcSqliteDriver(
        url = "jdbc:sqlite:$testDbFileName",
        properties = Properties(),
        schema = OtpEntriesDatabase.Schema,
    )
    private val queries = OtpEntriesQueries(sqlDriver)
    private val mapper = OtpEntryMapper()
    private val testDispatcher = UnconfinedTestDispatcher()
    private val currentMillis = AtomicLong(1_000L)

    private val sut = SqliteOtpDb(
        otpEntriesQueries = { queries },
        mapper = mapper,
        ioDispatcher = testDispatcher,
        computationDispatcher = testDispatcher,
        currentTime = { Instant.fromEpochMilliseconds(currentMillis.get()) },
    )

    @Test
    fun `observe all otp empty`() =
        runTest(testDispatcher) {
            val expected = emptyList<OtpInfo>()

            val actual = sut.all().first()

            assertEquals(expected, actual)
        }

    @Test
    fun `get all otp empty`() =
        runTest(testDispatcher) {
            val expected = emptyList<OtpInfo>()

            val actual = sut.getAll()

            assertEquals(expected, actual)
        }

    @Test
    fun `otp inserted`() =
        runTest(testDispatcher) {
            val codeEntry = OtpInfo(
                id = Uuid.random().toHexString(),
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(0)),
                    period = 30.seconds,
                ),
                name = "test",
                issuer = "test",
                note = "test",
                usageCount = 0,
            )
            val expected = listOf(codeEntry)

            sut.insert(codeEntry)
            val actual = sut.getAll()

            assertContentEquals(expected, actual)
        }

    @Test
    fun `otp is found by id`() =
        runTest(testDispatcher) {
            val wanted = OtpInfo(
                id = "wanted",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "wanted",
                issuer = null,
                note = null,
                usageCount = 0,
            )
            sut.insert(wanted.copy(id = "other", name = "other"))
            sut.insert(wanted)

            val actual = sut.get("wanted")

            assertEquals(wanted, actual)
        }

    @Test
    fun `unknown id is not found`() =
        runTest(testDispatcher) {
            val actual = sut.get("unknown")

            assertNull(actual)
        }

    @Test
    fun `stored secret is found`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "stored",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1, 2, 3)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
                note = null,
                usageCount = 0,
            )
            sut.insert(entry)

            val isFound = sut.hasSecret(Secret(byteArrayOf(1, 2, 3)))

            assertTrue(isFound)
        }

    @Test
    fun `other secret is not found`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "stored",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1, 2, 3)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
                note = null,
                usageCount = 0,
            )
            sut.insert(entry)

            val isFound = sut.hasSecret(Secret(byteArrayOf(1, 2, 4)))

            assertFalse(isFound)
        }

    @Test
    fun `secret is not found in an empty store`() =
        runTest(testDispatcher) {
            val isFound = sut.hasSecret(Secret(byteArrayOf(1, 2, 3)))

            assertFalse(isFound)
        }

    @Test
    fun `new secret is inserted and reported as new`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "new",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(5, 6, 7)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = true to listOf(entry)

            val actual = sut.insertIfNewSecret(entry) to sut.getAll()

            assertEquals(expected, actual)
        }

    @Test
    fun `known secret is not inserted and reported as known`() =
        runTest(testDispatcher) {
            val stored = OtpInfo(
                id = "stored",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(5, 6, 7)),
                    period = 30.seconds,
                ),
                name = "stored",
                issuer = "issuer",
            )
            val duplicate = stored.copy(id = "duplicate", name = "duplicate")
            sut.insert(stored)
            val expected = false to listOf(stored)

            val actual = sut.insertIfNewSecret(duplicate) to sut.getAll()

            assertEquals(expected, actual)
        }

    @Test
    fun `otp deleted`() =
        runTest(testDispatcher) {
            val deletedEntry = OtpInfo(
                id = "deleted",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(0)),
                    period = 30.seconds,
                ),
                name = "deleted",
                issuer = "issuer",
                note = null,
                usageCount = 0,
            )
            val keptEntry = OtpInfo(
                id = "kept",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "kept",
                issuer = "issuer",
                note = null,
                usageCount = 0,
            )
            sut.insert(deletedEntry)
            sut.insert(keptEntry)
            val expected = listOf(keptEntry)

            sut.delete("deleted")
            val actual = sut.getAll()

            assertContentEquals(expected, actual)
        }

    @Test
    fun `otp counter updated`() =
        runTest(testDispatcher) {
            val secret = Secret(byteArrayOf(0))
            val entry = OtpInfo(
                id = "counter-entry",
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = secret,
                    counter = 0L,
                ),
                name = "name",
                issuer = "issuer",
                note = null,
                usageCount = 0,
            )
            val updated = entry.copy(
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = secret,
                    counter = 1L,
                ),
            )
            sut.insert(entry)
            val expected = listOf(updated)

            sut.update(updated)
            val actual = sut.getAll()

            assertEquals(expected, actual)
        }

    @Test
    fun `an unreadable row does not deny the readable ones`() =
        runTest(testDispatcher) {
            queries.insertOtpEntry(
                id = "readable-one",
                otpType = "TOTP",
                name = "first",
                issuer = "issuer",
                note = null,
                secret = byteArrayOf(0),
                digits = 6,
                hashingAlgorithm = "SHA1",
                counter = null,
                period = 30,
                usageCount = 0,
            ).await()
            queries.insertOtpEntry(
                id = "unreadable",
                otpType = "STEAM",
                name = "second",
                issuer = "issuer",
                note = null,
                secret = byteArrayOf(0),
                digits = 6,
                hashingAlgorithm = "SHA1",
                counter = null,
                period = 30,
                usageCount = 0,
            ).await()
            queries.insertOtpEntry(
                id = "readable-two",
                otpType = "HOTP",
                name = "third",
                issuer = "issuer",
                note = null,
                secret = byteArrayOf(0),
                digits = 6,
                hashingAlgorithm = "SHA1",
                counter = 0,
                period = null,
                usageCount = 0,
            ).await()
            val expected = listOf("readable-one", "readable-two")

            val actual = sut.all().first().map(OtpInfo::id) to sut.getAll().map(OtpInfo::id)

            assertOn(actual) {
                assertEquals(expected, first)
                assertEquals(expected, second)
            }
        }

    @Test
    fun `a row with an unknown hashing algorithm does not deny the readable ones`() =
        runTest(testDispatcher) {
            queries.insertOtpEntry(
                id = "readable",
                otpType = "TOTP",
                name = "first",
                issuer = "issuer",
                note = null,
                secret = byteArrayOf(0),
                digits = 6,
                hashingAlgorithm = "SHA1",
                counter = null,
                period = 30,
                usageCount = 0,
            ).await()
            queries.insertOtpEntry(
                id = "unreadable",
                otpType = "TOTP",
                name = "second",
                issuer = "issuer",
                note = null,
                secret = byteArrayOf(0),
                digits = 6,
                hashingAlgorithm = "MD5",
                counter = null,
                period = 30,
                usageCount = 0,
            ).await()
            val expected = listOf("readable")

            val actual = sut.all().first().map(OtpInfo::id) to sut.getAll().map(OtpInfo::id)

            assertOn(actual) {
                assertEquals(expected, first)
                assertEquals(expected, second)
            }
        }

    @Test
    fun `all otps inserted at once`() =
        runTest(testDispatcher) {
            val first = OtpInfo(
                id = "first",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "first",
                issuer = "issuer",
            )
            val second = OtpInfo(
                id = "second",
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA256,
                    digits = 8,
                    secret = Secret(byteArrayOf(2)),
                    counter = 3L,
                ),
                name = "second",
                issuer = "issuer",
            )
            val expected = listOf(first, second)

            sut.insertAll(expected)
            val actual = sut.getAll()

            assertContentEquals(expected, actual)
        }

    @Test
    fun `no otp is stored when one insert fails`() =
        runTest(testDispatcher) {
            val first = OtpInfo(
                id = "same-id",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "first",
                issuer = "issuer",
            )
            val second = first.copy(name = "second")
            val expected = emptyList<OtpInfo>()

            CoroutineScope(testDispatcher + CoroutineExceptionHandler { _, _ -> })
                .launch { sut.insertAll(listOf(first, second)) }
                .join()
            val actual = sut.getAll()

            assertEquals(expected, actual)
        }

    @Test
    fun `insert sets updated at from the time provider`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "inserted",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = listOf("inserted" to 1_000L)

            sut.insert(entry)
            val actual = queries.getAllOtpEntries().executeAsList().map { it.id to it.updatedAt }

            assertEquals(expected, actual)
        }

    @Test
    fun `update sets updated at from the time provider`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "updated",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = listOf("updated" to 2_000L)
            sut.insert(entry)

            currentMillis.set(2_000L)
            sut.update(entry.copy(name = "changed"))
            val actual = queries.getAllOtpEntries().executeAsList().map { it.id to it.updatedAt }

            assertEquals(expected, actual)
        }

    @Test
    fun `insert if new secret sets updated at from the time provider`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "new",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = listOf("new" to 1_000L)

            sut.insertIfNewSecret(entry)
            val actual = queries.getAllOtpEntries().executeAsList().map { it.id to it.updatedAt }

            assertEquals(expected, actual)
        }

    @Test
    fun `insert all sets updated at from the time provider`() =
        runTest(testDispatcher) {
            val first = OtpInfo(
                id = "first",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "first",
                issuer = "issuer",
            )
            val expected = listOf("first" to 1_000L, "second" to 1_000L)

            sut.insertAll(listOf(first, first.copy(id = "second")))
            val actual = queries.getAllOtpEntries().executeAsList().map { it.id to it.updatedAt }

            assertEquals(expected, actual)
        }

    @Test
    fun `usage count increment keeps updated at`() =
        runTest(testDispatcher) {
            val entry = OtpInfo(
                id = "used",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1)),
                    period = 30.seconds,
                ),
                name = "name",
                issuer = "issuer",
            )
            val expected = 1L to 1_000L
            sut.insert(entry)
            currentMillis.set(2_000L)

            queries.incrementOtpUsageCountById("used", "used")
            val actual = sut.getAll().single().usageCount to
                queries.getAllOtpEntries().executeAsList().single().updatedAt

            assertEquals(expected, actual)
        }

    @Test
    fun `delete records the removal in the same transaction`() =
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
            val expected = listOf("removed" to 3_000L)
            sut.insert(entry)

            currentMillis.set(3_000L)
            sut.delete("removed")
            val actual = queries.getAllRemovedOtpEntries().executeAsList().map {
                it.id to it.removedAt
            }

            assertEquals(expected, actual)
        }

    @AfterTest
    fun tearDown() {
        File(testDbFileName)
            .takeIf(File::exists)
            ?.delete()
    }
}
