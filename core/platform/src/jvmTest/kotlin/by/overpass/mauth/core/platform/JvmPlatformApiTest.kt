package by.overpass.mauth.core.platform

import by.overpass.mauth.core.platform.di.JvmPlatformApiGraph
import dev.zacsweers.metro.createGraphFactory
import java.util.Properties
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class JvmPlatformApiTest {

    private val props = Properties()

    private lateinit var graph: JvmPlatformApiGraph

    @BeforeTest
    fun setup() {
        graph = createGraphFactory<JvmPlatformApiGraph.Factory>()
            .create(props)
    }

    @Test
    fun testPropertiesReceived() {
        assertEquals(props, graph.properties)
    }
}
