package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.di.RootGraph
import by.overpas.mauth.main.FakeMainFlowDependencies
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.di.MainFlowGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootBackWhileLockedTest {

    private val backDispatcher = BackDispatcher()
    private lateinit var mainFlowGraph: MainFlowGraph
    private val graph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry(),
                backHandler = backDispatcher,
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
                lockChildBuilder = { componentContext ->
                    componentContext.backHandler.register(BackCallback { })
                    RootComponent.LockChild(FakeLockScreenComponent())
                },
            ),
        )
    private val sut: RootComponent = graph.rootComponent

    @Test
    fun `back while locked keeps Scan active in the main flow`() {
        mainFlowGraph.navigator.navigateToScan()

        backDispatcher.back()
        val actual = sut.main.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Scan>(actual)
    }
}
