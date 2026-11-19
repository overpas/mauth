package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.sync.GoogleDriveSyncNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootGoogleDriveSyncNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testRootGoogleDriveSyncNavigatorGraph =
        createGraphFactory<TestRootGoogleDriveSyncNavigatorGraph.Factory>().create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: GoogleDriveSyncNavigator

    @BeforeTest
    fun setup() {
        testRootGoogleDriveSyncNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToGoogleDriveSync()

        sut.close()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }
}
