package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.feature.edit.EditAccountNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class MainFlowEditAccountNavigatorTest {

    private val context = DefaultComponentContext(LifecycleRegistry())
    private val testMainFlowEditAccountNavigatorGraph =
        createGraphFactory<TestMainFlowEditAccountNavigatorGraph.Factory>().create(
            componentContext = context,
            mainFlowDependencies = FakeMainFlowDependencies(),
        )

    @Inject
    private lateinit var navigationStore: MainFlowNavigationStore

    @Inject
    private lateinit var accountsNavigator: AccountsNavigator

    @Inject
    private lateinit var sut: EditAccountNavigator

    @BeforeTest
    fun setup() {
        testMainFlowEditAccountNavigatorGraph.inject(this)
    }

    @Test
    fun `back pops to Accounts`() {
        accountsNavigator.navigateToEdit("github-id")

        sut.navigateBack()
        val actual = navigationStore.stack.value
            .active
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }
}
