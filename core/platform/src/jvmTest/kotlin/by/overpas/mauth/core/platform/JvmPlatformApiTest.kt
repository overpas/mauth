package by.overpas.mauth.core.platform

import by.overpas.mauth.core.platform.di.JvmPlatformGraph
import dev.zacsweers.metro.createGraphFactory
import kotlinx.serialization.builtins.serializer
import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class JvmPlatformApiTest {

    private val directory = createTempDirectory().toFile()
    private val dataDirectory = directory.resolve("data")
    private val props = Properties().apply {
        putAll(System.getProperties())
        setProperty("mauth.data.dir", dataDirectory.path)
    }

    private lateinit var sut: JvmPlatformGraph

    @BeforeTest
    fun setup() {
        sut = createGraphFactory<JvmPlatformGraph.Factory>()
            .create(properties = props)
    }

    @Test
    fun `properties received`() {
        val actual = sut.properties

        assertEquals(props, actual)
    }

    @Test
    fun `StateSaver received`() {
        val actual = sut.stateSaver

        assertNotNull(actual)
    }

    @Test
    fun `state is saved to the data folder`() {
        sut.stateSaver.register("key", String.serializer()) { "value" }

        sut.stateSaver()

        assertTrue { dataDirectory.resolve("saved_state.dat").isFile }
    }

    @Test
    fun `saved state is restored by the next graph`() {
        sut.stateSaver.register("key", String.serializer()) { "value" }

        sut.stateSaver()
        val actual = createGraphFactory<JvmPlatformGraph.Factory>()
            .create(properties = props)
            .stateSaver
            .consume("key", String.serializer())

        assertEquals("value", actual)
    }

    @AfterTest
    fun teardown() {
        directory.deleteRecursively()
    }
}
