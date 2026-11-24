package by.overpas.mauth.core.db.key

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.coroutines.toSuspendSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalSettingsApi::class)
class DbKeyStoreTest {

    private val settings = MapSettings()

    private val sut = DbKeyStore(lazyOf(settings.toSuspendSettings()))

    @Test
    fun `new key has sqlcipher raw key format`() =
        runTest {
            val key = sut.load()
            val isRawKey = Regex("x'[0-9A-F]{64}'").matches(key)

            assertTrue(isRawKey)
        }

    @Test
    fun `new key stored in settings`() =
        runTest {
            val key = sut.load()
            val stored = settings.getStringOrNull("db_key")

            assertEquals(key, stored)
        }

    @Test
    fun `second load returns same key`() =
        runTest {
            val first = sut.load()

            val second = sut.load()

            assertEquals(first, second)
        }

    @Test
    fun `stored key returned unchanged`() =
        runTest {
            settings.putString("db_key", "x'AB'")

            val key = sut.load()

            assertEquals("x'AB'", key)
        }
}
