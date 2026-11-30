package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.instancekeeper.InstanceKeeperDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultAccountsConfirmationTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )
    private val entry = OtpInfo(
        id = "totp-id",
        name = "octocat@example.com",
        issuer = "GitHub",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            period = 30.seconds,
        ),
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
    fun `export asks for the confirmation before it opens`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(entry)),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator),
                )
            val sut = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = graph.notificationStoreFactory.create(autoInit = true),
                confirmationRequests = requests,
            )
            val expected = listOf("export") to false

            sut.onExportClick()
            val actual = requests.requestKeys.toList() to navigator.isNavigateToExportCalled

            assertEquals(expected, actual)
        }

    @Test
    fun `export opens after the confirmation`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(entry)),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator),
                )
            val sut = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = graph.notificationStoreFactory.create(autoInit = true),
                confirmationRequests = requests,
            )

            sut.onExportClick()
            requests.confirm("export")

            assertTrue(navigator.isNavigateToExportCalled)
        }

    @Test
    fun `remove asks for the confirmation before the account goes`() =
        runTest(testDispatcher) {
            val otpDb = FakeOtpDb(listOf(entry))
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = otpDb,
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val sut = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = graph.notificationStoreFactory.create(autoInit = true),
                confirmationRequests = requests,
            )
            val expected = listOf("remove") to listOf(entry)

            sut.onAccountLongClick("totp-id")
            sut.onRemoveClick()
            sut.onRemoveConfirm()
            val actual = requests.requestKeys.toList() to otpDb.currentEntries

            assertEquals(expected, actual)
        }

    @Test
    fun `remove deletes the account after the confirmation`() =
        runTest(testDispatcher) {
            val otpDb = FakeOtpDb(listOf(entry))
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = otpDb,
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val sut = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = graph.notificationStoreFactory.create(autoInit = true),
                confirmationRequests = requests,
            )
            val expected = emptyList<OtpInfo>()

            sut.onAccountLongClick("totp-id")
            sut.onRemoveClick()
            sut.onRemoveConfirm()
            requests.confirm("remove")
            val actual = otpDb.currentEntries

            assertEquals(expected, actual)
        }

    @Test
    fun `a confirmation of another key changes nothing`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val otpDb = FakeOtpDb(listOf(entry))
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = otpDb,
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator),
                )
            val sut = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = graph.notificationStoreFactory.create(autoInit = true),
                confirmationRequests = requests,
            )
            val expected = listOf(entry) to false

            sut.onAccountLongClick("totp-id")
            sut.onRemoveClick()
            sut.onRemoveConfirm()
            requests.confirm("sync-on")
            val actual = otpDb.currentEntries to navigator.isNavigateToExportCalled

            assertEquals(expected, actual)
        }

    @Test
    fun `a confirmation after a recreation with the retained state reaches the account once`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(entry)),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator),
                )
            val notificationStore = graph.notificationStoreFactory.create(autoInit = true)
            val instanceKeeper = InstanceKeeperDispatcher()
            val firstLifecycle = LifecycleRegistry(initialState = Lifecycle.State.RESUMED)
            graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    lifecycle = firstLifecycle,
                    instanceKeeper = instanceKeeper,
                ),
                notificationStore = notificationStore,
                confirmationRequests = requests,
            )
            firstLifecycle.destroy()
            val sut = graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    lifecycle = LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
                    instanceKeeper = instanceKeeper,
                ),
                notificationStore = notificationStore,
                confirmationRequests = requests,
            )
            val expected = 1 to listOf("export")

            sut.onExportClick()
            requests.confirm("export")
            val actual = navigator.navigateToExportCount to requests.requestKeys.toList()

            assertEquals(expected, actual)
        }
}
