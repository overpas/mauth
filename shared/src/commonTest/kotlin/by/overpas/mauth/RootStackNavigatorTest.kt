package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class RootStackNavigatorTest {

    private val graphContext = DefaultComponentContext(LifecycleRegistry())
    private val graph = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = graphContext,
            rootDependencies = FakeRootDependencies(),
        )

    private val stackNavigation = StackNavigation<Config>()
    private val navigator = RootStackNavigator(
        componentContext = DefaultComponentContext(LifecycleRegistry()),
        rootGraphProviders = graph,
        childFactory = FakeDefaultRootChildFactory.create(),
        stackNavigation = stackNavigation,
    )

    @Test
    fun `the stack starts on MainMenu`() {
        val actual = navigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.MainMenu>(actual)
    }

    @Test
    fun `the stack starts with a single entry`() {
        val actual = navigator.stack.value
            .items
            .size

        assertEquals(1, actual)
    }

    @Test
    fun `bringing AddManual to front makes it the active child`() {
        stackNavigation.bringToFront(Config.AddManual)

        val actual = navigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.AddManual>(actual)
    }

    @Test
    fun `popping from AddManual returns to MainMenu`() {
        stackNavigation.bringToFront(Config.AddManual)

        stackNavigation.pop()

        val actual = navigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.MainMenu>(actual)
    }
}
