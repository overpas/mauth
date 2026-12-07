package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.otp.GeneratedOtp
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_toast_changes_saved
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class AccountsEditUiTest : ComposeUiTestBase() {

    private val totpConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("Hello, world!".encodeToByteArray()),
        period = 30.seconds,
    )
    private val totpEntry = OtpInfo(
        id = "github-id",
        name = "octocat@example.com",
        issuer = "GitHub",
        config = totpConfig,
    )
    private val otpGenerator = FakeOtpGenerator(
        otps = mapOf(totpConfig to GeneratedOtp(code = "482913", secondsLeft = 18)),
    )
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )

    @Test
    fun editedAccountShowsTheMessage() =
        runUltronUiTest {
            val flowDependencies = FakeAccountsFlowDependencies()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    flowDependencies = flowDependencies,
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                flowDependencies.accountResults.post(AccountResult.Edited("github-id"))

                assertToastTextEquals(getString(Res.string.accounts_toast_changes_saved))
            }
        }

    @Test
    fun editedAccountIsMarkedInTheList() =
        runUltronUiTest {
            val flowDependencies = FakeAccountsFlowDependencies()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = flowDependencies,
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                flowDependencies.accountResults.post(AccountResult.Edited("github-id"))

                assertFirstAccountIsMarked()
            }
        }

    @Test
    fun editMenuItemNavigatesToTheEditScreenOfTheAccount() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                longClickFirstAccount()
                clickEditMenuItem()
                waitForIdle()
                waitUntil { navigator.navigatedToEditAccountId != null }

                assertEquals("github-id", navigator.navigatedToEditAccountId)
            }
        }
}
