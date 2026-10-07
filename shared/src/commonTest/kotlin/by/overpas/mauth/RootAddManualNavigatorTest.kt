package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.add.manual.AddManualNavigator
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
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: AddManualNavigator

    @BeforeTest
    fun setup() {
        testRootNavigationGraph.inject(this)
    }

    @Test
    fun `navigateToMainMenu returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToAddManually()

        sut.navigateToMainMenu()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }

    @Test
    fun `navigateToMainMenu leaves a single entry on the stack`() {
        accountsNavigator.navigateToAddManually()

        sut.navigateToMainMenu()
        val actual = rootNavigator.stack.value
            .items
            .size

        assertEquals(1, actual)
    }
}
