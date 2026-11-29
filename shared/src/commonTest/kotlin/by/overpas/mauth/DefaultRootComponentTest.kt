package by.overpas.mauth

import by.overpas.mauth.di.RootGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals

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
        val main = sut.child.value
        val expected = listOf(true, true)

        appLock.lock()
        val locked = sut.child.value
        appLock.unlock()
        val unlocked = sut.child.value
        val actual = listOf(locked is RootComponent.Child.Lock, unlocked === main)

        assertEquals(expected, actual)
    }
}
