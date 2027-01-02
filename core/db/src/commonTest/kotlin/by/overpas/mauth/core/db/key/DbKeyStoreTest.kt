package by.overpas.mauth.core.db.key

import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DbKeyStoreTest {

    private val values = mutableMapOf<String, String>()

    private val sut = DbKeyStore(FakeSecureStorage(values))

    @Test
    fun `new key has sqlcipher raw key format`() =
        runTest {
            val key = sut.load {}
            val isRawKey = Regex("x'[0-9A-F]{64}'").matches(key)

            assertTrue(isRawKey)
        }

    @Test
    fun `new key stored in the secure storage`() =
        runTest {
            val key = sut.load {}
            val stored = values["db_key"]

            assertEquals(key, stored)
        }

    @Test
    fun `second load returns same key`() =
        runTest {
            val first = sut.load {}

            val second = sut.load {}

            assertEquals(first, second)
        }

    @Test
    fun `stored key returned unchanged`() =
        runTest {
            values["db_key"] = "x'AB'"

            val key = sut.load {}

            assertEquals("x'AB'", key)
        }

    @Test
    fun `key that cannot be read is never replaced`() =
        runTest {
            val sut = DbKeyStore(
                FakeSecureStorage(
                    values = values,
                    readFailure = IllegalStateException("locked"),
                ),
            )
            values["db_key"] = "x'AB'"
            val expected = "no key" to "x'AB'"

            val loaded = flow { emit(sut.load {}) }
                .catch { emit("no key") }
                .first()
            val actual = loaded to values["db_key"]

            assertEquals(expected, actual)
        }

    @Test
    fun `missing key deletes the database before the new key is stored`() =
        runTest {
            val storedKeysAtDeletion = mutableListOf<String?>()
            val expected = listOf<String?>(null)

            sut.load { storedKeysAtDeletion.add(values["db_key"]) }

            assertEquals(expected, storedKeysAtDeletion)
        }

    @Test
    fun `stored key deletes nothing`() =
        runTest {
            values["db_key"] = "x'AB'"
            var deletions = 0

            sut.load { deletions++ }

            assertEquals(0, deletions)
        }

    @Test
    fun `key that cannot be read deletes nothing`() =
        runTest {
            val sut = DbKeyStore(
                FakeSecureStorage(
                    values = values,
                    readFailure = IllegalStateException("locked"),
                ),
            )
            var deletions = 0

            flow { emit(sut.load { deletions++ }) }
                .catch { emit("no key") }
                .first()

            assertEquals(0, deletions)
        }
}
