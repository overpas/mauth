package by.overpass.mauth.feature.otp

import by.overpass.mauth.feature.otp.di.OtpGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraph
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultOtpComponentTest {

    private val graph = createGraphFactory<OtpGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            dependencies = createGraph<TestOtpDependenciesGraph>(),
        )
    private val component = graph.component

    @Test
    fun stateContainsCode() {
        val expected = OtpState("123456")

        val actual = component.state.value

        assertEquals(expected, actual)
    }
}
