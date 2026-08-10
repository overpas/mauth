package by.overpas.mauth

import by.overpas.mauth.feature.main.menu.MainMenuNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootMainMenuNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testRootMainMenuNavigatorGraph = createGraphFactory<TestRootMainMenuNavigatorGraph.Factory>()
        .create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var navigator: MainMenuNavigator

    @BeforeTest
    fun setup() {
        testRootMainMenuNavigatorGraph.inject(this)
    }

    @Test
    fun `navigateToAddManually brings AddManual to front in RootNavigator`() {
        navigator.navigateToAddManually()

        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.AddManual>(actual)
    }
}
