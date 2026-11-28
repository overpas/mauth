package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.add.scan.ScanNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class RootScanNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val accountsComponent = FakeAccountsComponent()
    private val testRootScanNavigatorGraph =
        createGraphFactory<TestRootScanNavigatorGraph.Factory>().create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(
                rootChildFactory = FakeDefaultRootChildFactory(
                    accountsComponent = accountsComponent,
                ),
            ),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: ScanNavigator

    @BeforeTest
    fun setup() {
        testRootScanNavigatorGraph.inject(this)
    }

    @Test
    fun `onAccountAdded returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToScan()

        sut.onAccountAdded("github-id")
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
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
    fun `navigateToAddManually replaces Scan with AddManual in RootNavigator`() {
        val expected = listOf(Config.Accounts, Config.AddManual)
        accountsNavigator.navigateToScan()

        sut.navigateToAddManually()
        val actual = rootNavigator.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `close returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToScan()

        sut.close()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }

    @Test
    fun `close leaves a single entry on the stack`() {
        accountsNavigator.navigateToScan()

        sut.close()
        val actual = rootNavigator.stack.value
            .items
            .size

        assertEquals(1, actual)
    }
}
