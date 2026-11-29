package by.overpas.mauth

import by.overpas.mauth.di.RootGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertSame

internal class DefaultRootComponentTest {

    private val appLock = FakeAppLock()
    private val sut: RootComponent = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry().apply { create() },
            ),
            rootDependencies = FakeRootDependencies(appLock = appLock),
        )
        .rootComponent

    @Test
    fun `main flow instance survives lock and unlock`() {
        val expected = sut.child.value

        appLock.lock()
        appLock.unlock()
        val actual = sut.child.value

        assertSame(expected, actual)
    }
}
