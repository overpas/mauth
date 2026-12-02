package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.di.RootGraph
import by.overpas.mauth.main.FakeMainFlowDependencies
import by.overpas.mauth.main.di.MainFlowGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootNavigationWhileLockedTest {

    private lateinit var mainFlowGraph: MainFlowGraph
    private val graph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry().apply { create() },
            ),
            rootDependencies = FakeRootDependencies(
                appLock = FakeAppLock(AppLockState.Locked),
                mainFlowEntryPointFactory = { componentContext ->
                    createGraphFactory<MainFlowGraph.Factory>()
                        .create(
                            componentContext = componentContext,
                            mainFlowDependencies = FakeMainFlowDependencies(),
                        )
                        .also { mainFlowGraph = it }
                },
            ),
        )
    private val sut: RootComponent = graph.rootComponent

    @Test
    fun `navigating the main flow while locked keeps the lock child`() {
        mainFlowGraph.navigator.navigateToScan()
        val actual = sut.child.value

        assertIs<RootComponent.Child.Lock>(actual)
    }
}
