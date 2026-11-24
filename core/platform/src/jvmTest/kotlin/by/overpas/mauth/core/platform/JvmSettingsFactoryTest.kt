package by.overpas.mauth.core.platform

import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class JvmSettingsFactoryTest {

    private val dataDir = createTempDirectory("mauth-settings-test").toFile()
    private val appDataPathProvider = AppDataPathProvider(
        Properties().apply {
            putAll(System.getProperties())
            setProperty("mauth.data.dir", dataDir.resolve("mAuth").path)
        },
    )
    private val sut = JvmSettingsFactory(appDataPathProvider)

    @Test
    fun `a stored value is read by a new instance`() {
        val expected = "value"
        JvmSettingsFactory(appDataPathProvider)
            .create()
            .putString("key", "value")

        val actual = sut.create().getStringOrNull("key")

        assertEquals(expected, actual)
    }

    @Test
    fun `a missing value is null`() {
        val actual = sut.create().getStringOrNull("missing")

        assertEquals(null, actual)
    }

    @AfterTest
    fun tearDown() {
        dataDir.deleteRecursively()
    }
}
