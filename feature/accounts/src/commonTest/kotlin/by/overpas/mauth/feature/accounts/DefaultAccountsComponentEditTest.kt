package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultAccountsComponentEditTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val accountResults = FakeAccountResults()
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
    fun `edit from the menu opens the edit screen of the held account`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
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
                confirmationRequests = FakeConfirmationRequests(),
            )
            val expected = "totp-id"

            sut.onAccountLongClick("totp-id")
            sut.onEditClick()
            val actual = navigator.navigatedToEditAccountId

            assertEquals(expected, actual)
        }

    @Test
    fun `changes saved marks the edited account`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(
                        accountResults = accountResults,
                    ),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            val expected = "github-id"
            sut.component.state.collectCurrentOnBackground()

            accountResults.post(AccountResult.Edited("github-id"))
            runCurrent()
            val actual = sut.component.state.value.markedAccountId

            assertEquals(expected, actual)
        }
}
