package by.overpas.mauth.core.platform

import by.overpas.mauth.core.platform.di.JvmPlatformGraph
import dev.zacsweers.metro.createGraphFactory
import java.io.File
import java.util.Properties
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class JvmPlatformApiTest {

    private val props = Properties()
    private val savedStateFile = File("test_saved_state.dat")

    private lateinit var graph: JvmPlatformGraph

    @BeforeTest
    fun setup() {
        graph = createGraphFactory<JvmPlatformGraph.Factory>()
            .create(
                properties = props,
                savedStateFile = savedStateFile,
            )
    }

    @Test
    fun `properties received`() {
        val actual = graph.properties

        assertEquals(props, actual)
    }

    @Test
    fun `StateSaver received`() {
        val actual = graph.stateSaver

        assertNotNull(actual)
    }
}
