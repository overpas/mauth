package by.overpas.mauth.main

import by.overpas.mauth.FakeAccountsComponent
import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.add.importing.ImportNavigator
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class MainFlowImportNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val accountsComponent = FakeAccountsComponent()
    private val testMainFlowImportNavigatorGraph =
        createGraphFactory<TestMainFlowImportNavigatorGraph.Factory>().create(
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
    private lateinit var sut: ImportNavigator

    @BeforeTest
    fun setup() {
        testMainFlowImportNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in MainFlowNavigator`() {
        accountsNavigator.navigateToImport()

        sut.close()
        val actual = mainFlowNavigator.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `navigateToScan replaces Import with Scan in MainFlowNavigator`() {
        val expected = listOf(Config.Accounts, Config.Scan)
        accountsNavigator.navigateToImport()

        sut.navigateToScan()
        val actual = mainFlowNavigator.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `navigateToAddManually replaces Import with AddManual in MainFlowNavigator`() {
        val expected = listOf(Config.Accounts, Config.AddManual)
        accountsNavigator.navigateToImport()

        sut.navigateToAddManually()
        val actual = mainFlowNavigator.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `onImported returns to Accounts in MainFlowNavigator`() {
        accountsNavigator.navigateToImport()

        sut.onImported(22)
        val actual = mainFlowNavigator.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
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
