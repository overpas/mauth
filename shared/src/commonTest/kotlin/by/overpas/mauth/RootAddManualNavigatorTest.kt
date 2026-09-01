package by.overpas.mauth

import by.overpas.mauth.feature.add.manual.AddManualNavigator
import by.overpas.mauth.feature.main.menu.MainMenuNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class RootAddManualNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testRootNavigationGraph = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var mainMenuNavigator: MainMenuNavigator

    @Inject
    private lateinit var navigator: AddManualNavigator

    @BeforeTest
    fun setup() {
        testRootNavigationGraph.inject(this)
    }

    @Test
    fun `navigateToMainMenu returns to MainMenu in RootNavigator`() {
        mainMenuNavigator.navigateToAddManually()

        navigator.navigateToMainMenu()

        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.MainMenu>(actual)
    }

    @Test
    fun `navigateToMainMenu leaves a single entry on the stack`() {
        mainMenuNavigator.navigateToAddManually()

        navigator.navigateToMainMenu()

        val actual = rootNavigator.stack.value
            .items
            .size

        assertEquals(1, actual)
    }
}
