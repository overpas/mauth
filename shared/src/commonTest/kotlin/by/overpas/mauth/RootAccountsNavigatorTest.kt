package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootAccountsNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testRootAccountsNavigatorGraph =
        createGraphFactory<TestRootAccountsNavigatorGraph.Factory>().create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var sut: AccountsNavigator

    @BeforeTest
    fun setup() {
        testRootAccountsNavigatorGraph.inject(this)
    }

    @Test
    fun `navigateToAddManually brings AddManual to front in RootNavigator`() {
        sut.navigateToAddManually()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.AddManual>(actual)
    }

    @Test
    fun `navigateToScan brings Scan to front in RootNavigator`() {
        sut.navigateToScan()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Scan>(actual)
    }

    @Test
    fun `navigateToImport brings Import to front in RootNavigator`() {
        sut.navigateToImport()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Import>(actual)
    }

    @Test
    fun `navigateToExport brings Export to front in RootNavigator`() {
        sut.navigateToExport()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Export>(actual)
    }

    @Test
    fun `navigateToGoogleDriveSync brings GoogleDriveSync to front in RootNavigator`() {
        sut.navigateToGoogleDriveSync()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.GoogleDriveSync>(actual)
    }

    @Test
    fun `navigateToAppLock brings AppLock to front in RootNavigator`() {
        sut.navigateToAppLock()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.AppLockSettings>(actual)
    }
}
