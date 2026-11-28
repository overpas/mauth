package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.export.ExportNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootExportNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testRootExportNavigatorGraph =
        createGraphFactory<TestRootExportNavigatorGraph.Factory>().create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: ExportNavigator

    @BeforeTest
    fun setup() {
        testRootExportNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToExport()

        sut.close()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }
}
