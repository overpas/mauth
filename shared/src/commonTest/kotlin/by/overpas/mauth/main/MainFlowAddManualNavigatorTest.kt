package by.overpas.mauth.main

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

internal class MainFlowAddManualNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testMainFlowNavigationGraph =
        createGraphFactory<TestMainFlowNavigationGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: AddManualNavigator

    @BeforeTest
    fun setup() {
        testMainFlowNavigationGraph.inject(this)
    }

    @Test
    fun `navigateBack returns to Accounts in the main flow stack`() {
        accountsNavigator.navigateToAddManually()

        sut.navigateBack()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `navigateBack leaves a single entry on the stack`() {
        accountsNavigator.navigateToAddManually()

        sut.navigateBack()
        val actual = navigationStore.stack.value
            .items
            .size

        assertEquals(1, actual)
    }
}
