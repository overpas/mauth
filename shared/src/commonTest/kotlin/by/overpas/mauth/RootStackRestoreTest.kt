package by.overpas.mauth

import by.overpas.mauth.di.RootGraph
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.FakeMainFlowDependencies
import by.overpas.mauth.main.di.MainFlowGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class RootStackRestoreTest {

    private val stateKeeper = StateKeeperDispatcher()
    private lateinit var previousMainFlowGraph: MainFlowGraph
    private val previousGraph = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry(),
                stateKeeper = stateKeeper,
            ),
            rootDependencies = FakeRootDependencies(
                mainFlowEntryPointFactory = { componentContext ->
                    createGraphFactory<MainFlowGraph.Factory>()
                        .create(
                            componentContext = componentContext,
                            mainFlowDependencies = FakeMainFlowDependencies(),
                        )
                        .also { previousMainFlowGraph = it }
                },
            ),
        )
    private val previous: RootComponent = previousGraph.rootComponent
    private val sut: RootComponent by lazy {
        createGraphFactory<RootGraph.Factory>()
            .create(
                componentContext = DefaultComponentContext(
                    lifecycle = LifecycleRegistry(),
                    stateKeeper = StateKeeperDispatcher(stateKeeper.save()),
                ),
                rootDependencies = FakeRootDependencies(),
            )
            .rootComponent
    }

    @Test
    fun `restored stack keeps Scan on top of Accounts`() {
        val expected = listOf(Config.Accounts, Config.Scan)
        previousMainFlowGraph.navigator.navigateToScan()

        val actual = assertIs<RootComponent.Child.Main>(sut.child.value).component.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }
}
