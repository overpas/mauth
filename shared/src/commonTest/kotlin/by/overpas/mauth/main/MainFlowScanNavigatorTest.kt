package by.overpas.mauth.main

import by.overpas.mauth.FakeAccountsComponent
import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.add.scan.ScanNavigator
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class MainFlowScanNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val accountsComponent = FakeAccountsComponent()
    private val testMainFlowScanNavigatorGraph =
        createGraphFactory<TestMainFlowScanNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(
                mainFlowChildFactory = FakeDefaultMainFlowChildFactory(
                    accountsComponent = accountsComponent,
                ),
            ),
        )

    @Inject
    private lateinit var mainFlowNavigator: MainFlowNavigator

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: ScanNavigator

    @BeforeTest
    fun setup() {
        testMainFlowScanNavigatorGraph.inject(this)
    }

    @Test
    fun `onAccountAdded returns to Accounts in MainFlowNavigator`() {
        accountsNavigator.navigateToScan()

        sut.onAccountAdded("github-id")
        val actual = mainFlowNavigator.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `onAccountAdded gives the account id to Accounts`() {
        val expected = listOf("github-id")
        accountsNavigator.navigateToScan()

        sut.onAccountAdded("github-id")
        val actual = accountsComponent.addedAccountIds

        assertEquals(expected, actual)
    }

    @Test
    fun `navigateToAddManually replaces Scan with AddManual in MainFlowNavigator`() {
        val expected = listOf(Config.Accounts, Config.AddManual)
        accountsNavigator.navigateToScan()

        sut.navigateToAddManually()
        val actual = mainFlowNavigator.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `close returns to Accounts in MainFlowNavigator`() {
        accountsNavigator.navigateToScan()

        sut.close()
        val actual = mainFlowNavigator.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `close leaves a single entry on the stack`() {
        accountsNavigator.navigateToScan()

        sut.close()
        val actual = mainFlowNavigator.stack.value
            .items
            .size

        assertEquals(1, actual)
    }
}
