package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createDynamicGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultAccountsComponentStateTest {

    private val testDispatcher = StandardTestDispatcher()
    private val storeFactory = DefaultStoreFactory()
    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val githubItem = AccountItem(
        id = "github-id",
        issuer = "GitHub",
        name = "octocat@example.com",
        code = "482913",
        kind = AccountItem.Kind.Totp(secondsLeft = 18, periodSeconds = 30),
    )
    private val vpnItem = AccountItem(
        id = "vpn-id",
        issuer = "Office VPN",
        name = "ana",
        code = "640285",
        kind = AccountItem.Kind.Hotp(counter = 12L),
    )

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains the items of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    state = AccountsStore.State(items = listOf(githubItem, vpnItem), isLoaded = true),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(items = listOf(githubItem, vpnItem), isLoaded = true)

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the menu account of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    state = AccountsStore.State(items = listOf(githubItem, vpnItem), menuAccountId = "vpn-id"),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(items = listOf(githubItem, vpnItem), menuAccount = vpnItem)

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the confirmation account of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    state = AccountsStore.State(
                        items = listOf(githubItem, vpnItem),
                        confirmationAccountId = "github-id",
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(items = listOf(githubItem, vpnItem), confirmationAccount = githubItem)

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains the toast of the store`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    state = AccountsStore.State(
                        items = listOf(githubItem),
                        toast = AccountsStore.Toast(id = 1L, message = AccountsToast.EditComingSoon),
                    ),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(items = listOf(githubItem), toast = AccountsToast.EditComingSoon)

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state is loaded and empty when the store is loaded without items`() =
        runTest(testDispatcher) {
            val sut = createDynamicGraphFactory<AccountsGraph.Factory>(
                FakeBindings(
                    storeFactory = storeFactory,
                    state = AccountsStore.State(isLoaded = true),
                ),
            )
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val expected = AccountsState(items = emptyList(), isLoaded = true)

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @BindingContainer
    class FakeBindings(
        private val storeFactory: StoreFactory,
        private val state: AccountsStore.State,
    ) {

        @Provides
        fun testAccountsStoreFactory(): AccountsStoreFactory =
            AccountsStoreFactory {
                storeFactory.create(
                    name = "TestAccountsStore",
                    initialState = state,
                    executorFactory = coroutineExecutorFactory { },
                )
            }
    }
}
