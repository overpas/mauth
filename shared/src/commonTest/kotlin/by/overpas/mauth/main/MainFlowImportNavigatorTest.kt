package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.add.importing.ImportNavigator
import by.overpas.mauth.main.MainFlowNavigationStore.Config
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
    private val testMainFlowImportNavigatorGraph =
        createGraphFactory<TestMainFlowImportNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: ImportNavigator

    @BeforeTest
    fun setup() {
        testMainFlowImportNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in the main flow stack`() {
        accountsNavigator.navigateToImport()

        sut.close()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }

    @Test
    fun `navigateToScan replaces Import with Scan in the main flow stack`() {
        val expected = listOf(Config.Accounts, Config.Scan)
        accountsNavigator.navigateToImport()

        sut.navigateToScan()
        val actual = navigationStore.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }

    @Test
    fun `navigateToAddManually replaces Import with AddManual in the main flow stack`() {
        val expected = listOf(Config.Accounts, Config.AddManual)
        accountsNavigator.navigateToImport()

        sut.navigateToAddManually()
        val actual = navigationStore.stack.value
            .items
            .map { child -> child.configuration }

        assertEquals(expected, actual)
    }
}
