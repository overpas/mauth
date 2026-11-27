package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.lock.AppLockSettingsNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootAppLockSettingsNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testRootAppLockSettingsNavigatorGraph =
        createGraphFactory<TestRootAppLockSettingsNavigatorGraph.Factory>().create(
            componentContext = context,
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: AppLockSettingsNavigator

    @BeforeTest
    fun setup() {
        testRootAppLockSettingsNavigatorGraph.inject(this)
    }

    @Test
    fun `close returns to Accounts in RootNavigator`() {
        accountsNavigator.navigateToAppLock()

        sut.close()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.Accounts>(actual)
    }
}
