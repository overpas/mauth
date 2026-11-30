package by.overpas.mauth.main

import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class MainFlowNavigationStoreTest {

    private val graphContext = DefaultComponentContext(LifecycleRegistry())
    private val graph = createGraphFactory<TestMainFlowNavigationGraph.Factory>()
        .create(
            componentContext = graphContext,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    private val stackNavigation = StackNavigation<Config>()
    private val backDispatcher = BackDispatcher()
    private val sut = MainFlowNavigationStore(
        componentContext = DefaultComponentContext(
            lifecycle = LifecycleRegistry(),
            backHandler = backDispatcher,
        ),
        mainFlowGraphProviders = graph,
        childFactory = FakeDefaultMainFlowChildFactory.create(),
        stackNavigation = stackNavigation,
    )

    @Test
    fun `the stack starts on Accounts`() {
        val actual = sut.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `the stack starts with a single entry`() {
        val actual = sut.stack.value
            .items
            .size

        assertEquals(1, actual)
    }

    @Test
    fun `bringing AddManual to front makes it the active child`() {
        stackNavigation.bringToFront(Config.AddManual)

        val actual = sut.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.AddManual>(actual)
    }

    @Test
    fun `popping from AddManual returns to Accounts`() {
        stackNavigation.bringToFront(Config.AddManual)

        stackNavigation.pop()
        val actual = sut.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `back from Scan returns to Accounts`() {
        stackNavigation.bringToFront(Config.Scan)

        backDispatcher.back()
        val actual = sut.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }
}
