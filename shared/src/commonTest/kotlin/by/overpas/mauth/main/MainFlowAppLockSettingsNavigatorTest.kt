package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.lock.AppLockSettingsNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class MainFlowAppLockSettingsNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testMainFlowAppLockSettingsNavigatorGraph =
        createGraphFactory<TestMainFlowAppLockSettingsNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: AppLockSettingsNavigator

    @BeforeTest
    fun setup() {
        testMainFlowAppLockSettingsNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in the main flow stack`() {
        accountsNavigator.navigateToAppLockSettings()

        sut.close()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }
}
