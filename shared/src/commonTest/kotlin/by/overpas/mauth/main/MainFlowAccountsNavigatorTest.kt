package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class MainFlowAccountsNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testMainFlowAccountsNavigatorGraph =
        createGraphFactory<TestMainFlowAccountsNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var sut: AccountsNavigator

    @BeforeTest
    fun setup() {
        testMainFlowAccountsNavigatorGraph.inject(this)
    }

    @Test
    fun `navigateToAddManually brings AddManual to front in the main flow stack`() {
        sut.navigateToAddManually()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.AddManual>(actual)
    }

    @Test
    fun `navigateToScan brings Scan to front in the main flow stack`() {
        sut.navigateToScan()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Scan>(actual)
    }

    @Test
    fun `navigateToImport brings Import to front in the main flow stack`() {
        sut.navigateToImport()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Import>(actual)
    }

    @Test
    fun `edit opens EditAccount with the account id`() {
        val expected = Config.EditAccount("github-id")

        sut.navigateToEdit("github-id")
        val actual = navigationStore.stack.value
            .active
            .configuration

        assertEquals(expected, actual)
    }

    @Test
    fun `navigateToExport brings Export to front in the main flow stack`() {
        sut.navigateToExport()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Export>(actual)
    }

    @Test
    fun `navigateToGoogleDriveSync brings GoogleDriveSync to front in the main flow stack`() {
        sut.navigateToGoogleDriveSync()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.GoogleDriveSync>(actual)
    }

    @Test
    fun `navigateToAppLockSettings brings AppLock to front in the main flow stack`() {
        sut.navigateToAppLockSettings()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.AppLockSettings>(actual)
    }
}
