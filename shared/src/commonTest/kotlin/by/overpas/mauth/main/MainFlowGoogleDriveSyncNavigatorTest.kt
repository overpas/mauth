package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.sync.GoogleDriveSyncNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class MainFlowGoogleDriveSyncNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testMainFlowGoogleDriveSyncNavigatorGraph =
        createGraphFactory<TestMainFlowGoogleDriveSyncNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: GoogleDriveSyncNavigator

    @BeforeTest
    fun setup() {
        testMainFlowGoogleDriveSyncNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in the main flow stack`() {
        accountsNavigator.navigateToGoogleDriveSync()

        sut.close()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }
}
