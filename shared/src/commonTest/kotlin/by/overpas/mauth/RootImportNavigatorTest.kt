package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.add.importing.ImportNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class RootImportNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val accountsComponent = FakeAccountsComponent()
    private val testRootImportNavigatorGraph =
        createGraphFactory<TestRootImportNavigatorGraph.Factory>().create(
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
    private lateinit var sut: ImportNavigator

    @BeforeTest
    fun setup() {
        testRootImportNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToImport()

        sut.close()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }

    @Test
    fun `navigateToScan replaces Import with Scan in RootNavigator`() {
        val expected = listOf(Config.Accounts, Config.Scan)
        accountsNavigator.navigateToImport()

        sut.navigateToScan()
        val actual = rootNavigator.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `navigateToAddManually replaces Import with AddManual in RootNavigator`() {
        val expected = listOf(Config.Accounts, Config.AddManual)
        accountsNavigator.navigateToImport()

        sut.navigateToAddManually()
        val actual = rootNavigator.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `onImported returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToImport()

        sut.onImported(22)
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }

    @Test
    fun `onImported gives the count to Accounts`() {
        val expected = listOf(22)
        accountsNavigator.navigateToImport()

        sut.onImported(22)
        val actual = accountsComponent.importedCounts

        assertEquals(expected, actual)
    }
}
