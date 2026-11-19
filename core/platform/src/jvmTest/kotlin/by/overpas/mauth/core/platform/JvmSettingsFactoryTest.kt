package by.overpas.mauth.core.platform

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class JvmSettingsFactoryTest {

    private val dataDir = createTempDirectory("mauth-settings-test").toFile()
    private val sut = JvmSettingsFactory(File(dataDir, "saved_state.dat"))

    @Test
    fun `a stored value is read by a new instance`() {
        val expected = "value"
        JvmSettingsFactory(File(dataDir, "saved_state.dat"))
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
