package by.overpas.mauth.core.platform

import by.overpas.mauth.core.platform.di.JvmPlatformApiGraph
import dev.zacsweers.metro.createGraphFactory
import java.io.File
import java.util.Properties
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class JvmPlatformApiTest {

    private val props = Properties()
    private val savedStateFile = File("test_saved_state.dat")

    private lateinit var graph: JvmPlatformApiGraph

    @BeforeTest
    fun setup() {
        graph = createGraphFactory<JvmPlatformApiGraph.Factory>()
            .create(
                properties = props,
                savedStateFile = savedStateFile,
            )
    }

    @Test
    fun `properties received`() {
        assertEquals(props, graph.properties)
    }

    @Test
    fun `StateSaver received`() {
        graph.stateSaver
    }
}
