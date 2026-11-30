package by.overpas.mauth

import by.overpas.mauth.di.RootGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
internal class RootRelockWithoutSchedulerAdvanceTest {

    private val appLock = FakeAppLock()
    private val sut: RootComponent = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry().apply { create() },
            ),
            rootDependencies = FakeRootDependencies(
                appLock = appLock,
                mainDispatcher = UnconfinedTestDispatcher(),
            ),
        )
        .rootComponent

    @Test
    fun `lock shows the lock child without advancing a scheduler`() {
        appLock.lock()

        val actual = sut.child.value

        assertIs<RootComponent.Child.Lock>(actual)
    }
}
