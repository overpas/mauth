package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAccountsComponentNavigationTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeAccountsNavigator = FakeAccountsNavigator()
    private val graph = createGraphFactory<AccountsGraph.Factory>()
        .create(
            dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
            rootDependencies = FakeAccountsRootDependencies(
                navigator = fakeAccountsNavigator,
            ),
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onAddClick invokes navigator`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.onAddClick()
            advanceUntilIdle()

            assertTrue(fakeAccountsNavigator.isNavigateToAddManuallyCalled)
        }
}
