package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.export.ExportNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class MainFlowExportNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testMainFlowExportNavigatorGraph =
        createGraphFactory<TestMainFlowExportNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: ExportNavigator

    @BeforeTest
    fun setup() {
        testMainFlowExportNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in MainFlowNavigator`() {
        accountsNavigator.navigateToExport()

        sut.close()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }
}
