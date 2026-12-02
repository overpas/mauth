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
import com.arkivanov.essenty.lifecycle.create
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootBackWhileLockedTest {

    private val backDispatcher = BackDispatcher()
    private lateinit var mainFlowGraph: MainFlowGraph
    private val appLock = FakeAppLock(AppLockState.Locked)
    private val graph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry().apply { create() },
                backHandler = backDispatcher,
            ),
            rootDependencies = FakeRootDependencies(
                appLock = appLock,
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
                    RootComponent.Child.Lock(FakeLockScreenComponent())
                },
            ),
        )
    private val sut: RootComponent = graph.rootComponent

    @Test
    fun `back while locked keeps Scan active in the main flow`() {
        mainFlowGraph.navigator.navigateToScan()

        backDispatcher.back()
        appLock.unlock()
        val actual = assertIs<RootComponent.Child.Main>(sut.child.value).component.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Scan>(actual)
    }
}
