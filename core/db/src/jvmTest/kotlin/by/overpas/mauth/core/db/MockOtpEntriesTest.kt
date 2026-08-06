package by.overpas.mauth.core.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.junit.Test
import java.io.File
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.assertEquals

class MockOtpEntriesTest {

    private val testDbFileName = "mock-entries-test.db"
    private val sqlDriver = JdbcSqliteDriver(
        url = "jdbc:sqlite:$testDbFileName",
        properties = Properties(),
        schema = OtpEntriesDatabase.Schema,
    )
    private val queries = OtpEntriesQueries(sqlDriver)

    @Test
    fun `mock entries inserted into empty database`() {
        queries.insertMockEntriesIfEmpty()

        val actual = queries.getAllOtpEntries().executeAsList()

        assertEquals(3, actual.size)
    }

    @Test
    fun `mock entries readable by mapper`() {
        queries.insertMockEntriesIfEmpty()

        val actual = queries.getAllOtpEntries()
            .executeAsList()
            .map(OtpEntryMapper()::map)
            .map { otpInfo -> otpInfo.id }

        assertEquals(
            listOf("mock-totp-sha1", "mock-totp-sha256", "mock-hotp-sha1"),
            actual,
        )
    }

    @Test
    fun `mock entries not duplicated on second call`() {
        queries.insertMockEntriesIfEmpty()
        queries.insertMockEntriesIfEmpty()

        val actual = queries.getAllOtpEntries().executeAsList()

        assertEquals(3, actual.size)
    }

    @Test
    fun `existing entries left untouched`() {
        queries.insertOtpEntry(
            id = "already-there",
            otpType = "TOTP",
            name = "existing",
            issuer = "existing",
            note = null,
            secret = byteArrayOf(1, 2, 3),
            digits = 6,
            hashingAlgorithm = "SHA1",
            counter = null,
            period = 30,
            usageCount = 0,
        ).value

        queries.insertMockEntriesIfEmpty()

        val actual = queries.getAllOtpEntries()
            .executeAsList()
            .map { otpEntry -> otpEntry.id }

        assertEquals(listOf("already-there"), actual)
    }

    @AfterTest
    fun tearDown() {
        File(testDbFileName)
            .takeIf(File::exists)
            ?.delete()
    }
}
